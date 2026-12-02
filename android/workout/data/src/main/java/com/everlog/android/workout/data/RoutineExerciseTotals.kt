package com.everlog.android.workout.data

import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.workoutbuilder.data.getWeight
import com.everlog.android.workoutbuilder.data.isBetterThan
import com.everlog.android.workoutbuilder.data.isRepsEntered
import com.everlog.android.workoutbuilder.data.isTimeBased
import com.everlog.android.workoutbuilder.data.isWeightEntered
import com.everlog.android.workoutbuilder.data.isWithoutData
import com.everlog.android.workoutbuilder.data.model.RoutineExerciseDto
import com.everlog.android.workoutbuilder.data.model.SetDto

// The sets with reps or a time done, leaving out the ones saved as skipped
fun RoutineExerciseDto.getSetsWithData(): List<SetDto> = sets.filter { !it.isWithoutData() }

// Weight times reps for each set with a weight, or the weight alone for a set without reps
fun RoutineExerciseDto.getTotalWeight(unit: WeightUnit): Float = sets
    .filter { it.isWeightEntered() }
    .fold(0f) { total, set -> total + if (set.isRepsEntered()) set.getReps() * set.getWeight(unit) else set.getWeight(unit) }

fun RoutineExerciseDto.getTotalReps(): Int = sets.filter { it.isRepsEntered() }.sumOf { it.getReps() }

fun RoutineExerciseDto.getTotalTimeSeconds(): Int = sets.filter { it.isTimeBased() }.sumOf { it.getTimeSeconds() }

// The heaviest set, or with [compareWeight] off the one with the most reps; the first one on a tie
fun RoutineExerciseDto.getBestSet(compareWeight: Boolean): SetDto {
    var best = sets.firstOrNull()
    sets.forEach {
        if (it.isBetterThan(best, compareWeight)) {
            best = it
        }
    }
    return best ?: SetDto()
}
