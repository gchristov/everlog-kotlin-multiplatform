package com.everlog.android.template.data.session

import com.everlog.android.common.kotlin.Load
import com.everlog.android.common.kotlin.di.DefaultDispatcher
import com.everlog.android.common.kotlin.map
import com.everlog.android.common.kotlin.optional
import com.everlog.android.common.kotlin.zip
import com.everlog.android.exercise.data.ExerciseRepository
import com.everlog.android.exercise.data.model.library.LibraryExercise
import com.everlog.android.exercise.data.model.library.toELExercise
import com.everlog.android.template.data.Routine
import com.everlog.android.template.data.RoutineRepository
import com.everlog.android.template.data.model.RoutineDto
import com.everlog.android.template.data.resolveExercises
import com.everlog.android.template.data.toRoutine
import com.everlog.android.workoutbuilder.data.WorkoutBuilderIds
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.apache.commons.lang3.SerializationUtils

/**
 * One of the user's routines to edit, as it changes, with each exercise as the library or the user's own exercises
 * have it now, so a rename shows. An exercise neither has, e.g. a deleted own exercise, stays as the routine recorded
 * it, and so do all of them when the exercises can't be read.
 *
 * Unavailable with the routine's sync error, or [TemplateNotFoundException] once it's known not to exist.
 */
interface LoadTemplateUseCase {
    // [ids] are the screen's, so the routine's blocks don't clash with blocks it adds
    operator fun invoke(uuid: String, ids: WorkoutBuilderIds): Flow<Load<Routine>>
}

@ContributesBinding(AppScope::class)
@Inject
class RealLoadTemplateUseCase(
    @DefaultDispatcher private val dispatcher: CoroutineDispatcher,
    private val routineRepository: RoutineRepository,
    private val exerciseRepository: ExerciseRepository,
) : LoadTemplateUseCase {

    override operator fun invoke(uuid: String, ids: WorkoutBuilderIds): Flow<Load<Routine>> =
        combine(routineRepository.routine(uuid), exerciseRepository.libraryExercises(), exerciseRepository.ownExercises(), ::templateOf)
            .map { load -> load.map { it.toRoutine(ids) } }
            .flowOn(dispatcher)
}

internal fun templateOf(
    routine: Load<RoutineDto?>,
    global: Load<List<LibraryExercise>>,
    own: Load<List<LibraryExercise>>,
): Load<RoutineDto> {
    val exercises = global.optional().zip(own.optional()) { g, o -> g.orEmpty() + o.orEmpty() }
    return when (val joined = routine.zip(exercises) { r, current -> r?.withCurrentExercises(current) }) {
        is Load.Ready -> joined.value?.let { Load.Ready(it) } ?: Load.Unavailable(TemplateNotFoundException())
        Load.Loading -> Load.Loading
        is Load.Unavailable -> joined
    }
}

// A copy, so the cached routine isn't changed
private fun RoutineDto.withCurrentExercises(current: List<LibraryExercise>): RoutineDto {
    val byUuid = current.associate { it.uuid to it.toELExercise() }
    return SerializationUtils.clone(this).apply { resolveExercises(byUuid) }
}

class TemplateNotFoundException : IllegalStateException("The routine doesn't exist")
