package com.everlog.android.template.data

import com.everlog.android.common.kotlin.di.TestLab
import arrow.core.Either
import com.everlog.android.auth.data.UserSession
import com.everlog.android.auth.data.requireUserId
import com.everlog.android.common.data.store.DocumentStore
import com.everlog.android.common.firebase.FirestorePaths
import com.everlog.android.common.kotlin.Load
import com.everlog.android.common.kotlin.di.IoDispatcher
import com.everlog.android.datasync.CollectionSource
import com.everlog.android.datasync.DataSync
import com.everlog.android.datasync.DocumentSource
import com.everlog.android.datasync.FirestoreCollection
import com.everlog.android.datasync.FirestoreDocument
import com.everlog.android.datasync.SyncPlan
import com.everlog.android.template.data.model.RoutineDto
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import timber.log.Timber

interface RoutineRepository {
    /**
     * One of the user's routines as it changes, read from the cache, or null once it's known not to exist, e.g.
     * deleted on another phone. Null without a signed-in user.
     */
    fun routine(uuid: String): Flow<Load<Routine?>>

    /**
     * All of the user's routines (workout templates) as they change, in no particular order, once they've synced
     * from the server at least once. Empty without a signed-in user.
     */
    fun routines(): Flow<Load<List<Routine>>>

    /**
     * Saves the routines to the user's routines in one write, so either all of them are saved or
     * none are. Saving a routine again overwrites it, as routines are saved by their uuid.
     *
     * Like the rest of the app, it works offline: Firestore applies the write to its cache straight
     * away and sends it when back online. So if the server hasn't confirmed it within
     * [ServerTimeout], it counts as saved. It fails if the write is rejected, e.g. with no user.
     */
    suspend fun saveRoutines(routines: List<Routine>): Either<Throwable, Unit>

    /**
     * How many of the user's routines (workout templates) use each exercise, by the exercise's
     * uuid. An exercise in a routine twice counts once.
     */
    suspend fun exerciseTemplateCounts(): Either<Throwable, Map<String, Int>>

    companion object {
        const val ServerTimeout = 5_000L
    }
}

/**
 * @param testLabRoutines Where routines go during Test Lab runs, which keep them in memory so robots don't
 * create data
 */
@ContributesBinding(AppScope::class)
@Inject
class RealRoutineRepository(
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
    private val dataSync: DataSync,
    private val session: UserSession,
    private val testLab: TestLab,
    private val testLabRoutines: () -> DocumentStore<RoutineDto>,
) : RoutineRepository {

    // Its own document: the routines' cache may hold only some of them, so missing from it doesn't mean deleted
    override fun routine(uuid: String): Flow<Load<Routine?>> {
        val userId = session.user()?.id ?: return flowOf(Load.Ready(null))
        return dataSync.observe(
            DocumentSource("routine/$uuid", userId, FirestoreDocument(FirestorePaths.routines(userId).document(uuid), dispatcher, ::parseRoutine)),
        )
    }

    override fun routines(): Flow<Load<List<Routine>>> {
        val userId = session.user()?.id ?: return flowOf(Load.Ready(emptyList()))
        return dataSync.observe(
            CollectionSource(
                "routines",
                userId,
                SyncPlan.Whole,
                FirestoreCollection(FirestorePaths.routines(userId), dispatcher = dispatcher, parse = ::parseRoutine),
                // The routine screens cache single routines (UserRoutineStore), and counts need all of them
                completeOnly = true,
            ),
        )
    }

    override suspend fun saveRoutines(routines: List<Routine>): Either<Throwable, Unit> = withContext(dispatcher) {
        Either.catch {
            if (testLab.isRun()) {
                routines.forEach { testLabRoutines().create(it.toDto(), SetOptions.merge()) }
                return@catch
            }
            val collection = FirestorePaths.routines(session.requireUserId())
            val batch = FirebaseFirestore.getInstance().batch()
            routines.forEach { batch.set(collection.document(it.uuid), it.toDto().asMap(), SetOptions.merge()) }
            // commit() completes with null, so a plain await() can't tell a confirmed write from a timeout
            val confirmed = withTimeoutOrNull(RoutineRepository.ServerTimeout) { batch.commit().await(); true }
            if (confirmed == null) Timber.tag(TAG).w("Saved %d routines offline, they sync once back online", routines.size)
        }
    }

    override suspend fun exerciseTemplateCounts(): Either<Throwable, Map<String, Int>> =
        when (val load = routines().first { it != Load.Loading }) {
            is Load.Ready -> Either.Right(exerciseTemplateCounts(load.value))
            is Load.Unavailable -> Either.Left(load.error)
            Load.Loading -> error("Filtered out")
        }

    private companion object {
        const val TAG = "RoutineRepository"
    }
}

// How many of the routines use each exercise, by the exercise's uuid. An exercise in a routine twice counts once.
internal fun exerciseTemplateCounts(routines: List<Routine>): Map<String, Int> =
    routines
        .flatMap { routine -> routine.groups.flatMap { group -> group.exercises.mapNotNull { it.exercise?.uuid } }.toSet() }
        .groupingBy { it }
        .eachCount()

// Every template is written with its uuid, which is also its document's id
private fun parseRoutine(document: DocumentSnapshot): Routine? =
    document.toObject(RoutineDto::class.java)?.apply { if (uuid == null) uuid = document.id }?.toRoutine()
