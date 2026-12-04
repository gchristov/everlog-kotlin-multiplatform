package com.everlog.android.plan.data.store

import com.everlog.android.auth.data.UserSession
import com.everlog.android.auth.data.requireUserId
import com.everlog.android.common.firebase.FirestorePaths
import com.everlog.android.common.kotlin.Utils
import com.everlog.android.plan.data.getRoutinesToResolve
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.plan.data.resolveRoutines
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.store.RoutineDecorator
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.Source
import timber.log.Timber

/**
 * Class used to decorate a plan. Plans contain routine UUIDs which have to be resolved before the plan is displayed on the UI
 */
class PlanDecorator(private val session: UserSession, private val decorator: RoutineDecorator) {

    private val TAG = "PlanDecorator"

    fun decoratePlan(plan: PlanDto) {
        // Get routine UUIDs to resolve
        val routineUuids = plan.getRoutinesToResolve()
        if (routineUuids.isNotEmpty()) {
            // Decorate plans and routines
            plan.resolveRoutines(buildResolvedRoutines(routineUuids))
        }
    }

    private fun buildResolvedRoutines(routinesToResolve: Set<String>): Map<String, RoutineDto> {
        val resolvedRoutines = HashMap<String, RoutineDto>()
        val routineDecorator = decorator
        routinesToResolve.forEach {
            // Check local routines cache first
            val cachedRoutine = resolveRoutine(it, Source.CACHE)
            if (cachedRoutine != null) {
                // Cache HIT - use cache and refresh
                Timber.tag(TAG).d("Cache HIT: item=%s", it)
                routineDecorator.decorate(cachedRoutine)
                resolvedRoutines[it] = cachedRoutine
                Utils.runInBackground { 
                    resolveRoutine(it, Source.DEFAULT)?.let { remote ->
                        routineDecorator.decorate(remote)
                    }
                }
            } else {
                // Cache MISS - fetch and use remote
                Timber.tag(TAG).d("Cache MISS: item=%s", it)
                val routine = resolveRoutine(it, Source.DEFAULT)
                if (routine != null) {
                    routineDecorator.decorate(routine)
                    resolvedRoutines[it] = routine
                } else {
                    Timber.tag(TAG).d("Remote item is null: item=%s", it)
                }
            }
        }
        return resolvedRoutines
    }

    private fun resolveRoutine(uuid: String, source: Source): RoutineDto? {
        return try {
            val snapshot = Tasks.await(FirestorePaths.routines(session.requireUserId()).whereEqualTo(FieldPath.documentId(), uuid).get(source))
            if (snapshot.documents.isNotEmpty()) {
                snapshot.documents.first().toObject(RoutineDto::class.java)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Timber.tag(TAG).e(e)
            null
        }
    }
}