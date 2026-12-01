package com.everlog.android.workout.data

import com.everlog.android.common.data.model.exercise.getExercisesForSetIndex
import com.everlog.android.common.data.model.exercise.getTotalSetsCount
import com.everlog.android.common.data.model.set.SetDto
import com.everlog.android.common.data.model.set.isComplete
import com.everlog.android.common.data.model.set.isRepsEntered
import com.everlog.android.common.data.model.set.isRequiredRepsEntered
import com.everlog.android.common.data.model.workout.WorkoutDto
import com.everlog.android.common.data.model.workout.WorkoutState

/**
 * The next set to perform: the first incomplete one after the most recently completed set, so
 * it follows along when sets are done out of order. Wraps round to earlier skipped sets once
 * the later ones are complete.
 */
fun WorkoutDto.getNextIncompleteState(): WorkoutState? {
    val positions = ArrayList<Pair<WorkoutState, SetDto>>()
    getExerciseGroups().forEachIndexed { groupIndex, group ->
        for (setIndex in 0 until group.getTotalSetsCount()) {
            val exercisesForSetIndex = group.getExercisesForSetIndex(setIndex)
            exercisesForSetIndex.forEachIndexed { exerciseIndex, exercise ->
                val state = WorkoutState()
                state.groupIndex = groupIndex
                state.setIndex = setIndex
                state.exerciseIndex = exerciseIndex
                state.exercisesInGroup = exercisesForSetIndex.size
                positions.add(state to exercise.sets[setIndex])
            }
        }
    }
    // Sets completed together (e.g. a super set) share a time, so take the last one
    var lastCompleted = -1
    positions.forEachIndexed { index, (_, set) ->
        if (set.isComplete() && (lastCompleted < 0 || set.getCompletedDate() >= positions[lastCompleted].second.getCompletedDate())) {
            lastCompleted = index
        }
    }
    for (offset in 1..positions.size) {
        val (state, set) = positions[(lastCompleted + offset) % positions.size]
        // A set removed from a superset's round only keeps its place, it isn't done
        if (!set.isComplete() && !set.removed) {
            return state
        }
    }
    return null
}

// Fills in the template's reps and time where nothing was entered, so a set ticked as it is counts them
fun WorkoutDto.prefillRequiredMetrics() {
    getExerciseGroups().forEach { group ->
        group.exercises.forEach { exercise ->
            exercise.sets.forEach { set ->
                if (!set.isRepsEntered() && set.isRequiredRepsEntered()) {
                    set.updateReps(set.getRequiredReps())
                }
                if (!set.isTimeEntered() && set.isRequiredTimeEntered()) {
                    set.updateTimeSeconds(set.getRequiredTimeSeconds())
                }
            }
        }
    }
    clearRemainingTimes()
}

// Clears the countdowns of set timers, which don't survive the workout screen closing
fun WorkoutDto.clearRemainingTimes() {
    getExerciseGroups().forEach { group ->
        group.exercises.forEach { exercise ->
            exercise.sets.forEach { it.remainingTimeSeconds = null }
        }
    }
}
