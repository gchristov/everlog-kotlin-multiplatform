package com.everlog.android.workout.data.prefill

import com.everlog.android.common.data.model.exercise.ExerciseHistoryItem
import com.everlog.android.common.data.model.exercise.RoutineExerciseDto
import com.everlog.android.common.data.model.exercise.getName
import com.everlog.android.common.data.model.set.SetDto
import com.everlog.android.common.data.model.set.getWeight
import com.everlog.android.common.data.model.workout.WorkoutDto
import com.everlog.android.common.kotlin.WeightUnit
import timber.log.Timber

abstract class BaseWorkoutPrefillController {

    abstract fun tag(): String

    abstract fun prefill(source: PrefillSource,
                         setToPrefill: SetDto,
                         setIndex: Int,
                         settings: PrefillSettings)

    internal fun printExerciseMessage(setIndex: Int, message: String) {
        Timber.tag(tag()).d("[SET %s] %s",
                setIndex + 1, message)
    }

    internal fun printExerciseMessage(workout: WorkoutDto,
                                      exercise: RoutineExerciseDto,
                                      setIndex: Int, message: String) {
        Timber.tag(tag()).d("[%s] [%s] [%s] [SET %s] %s",
                workout.getName(), workout.getCompletedDateAsDate(), exercise.getName()?.uppercase(), setIndex + 1, message)
    }

    internal fun buildSetInfo(set: SetDto, weightUnit: WeightUnit): String {
        return String.format("weight=%.2f, reps=%d, time=%d", set.getWeight(weightUnit), set.getReps(), set.getTimeSeconds())
    }

    /**
     * What an exercise's sets are prefilled from.
     *
     * @param lastSession the most recent logged session of the exercise, if any
     * @param orm the 1RM to target, or 0 if there's no recent set to estimate it from (see BaseStatsController.calculate1RM),
     * in which case the last session's weights are used instead
     */
    class PrefillSource(val lastSession: ExerciseHistoryItem?, val orm: Float)
}