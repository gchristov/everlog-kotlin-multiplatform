package com.everlog.ui.adapters.exercise.group

import com.everlog.android.common.data.model.exercise.ExerciseGroupDto
import com.everlog.android.common.data.model.exercise.RoutineExerciseDto
import com.everlog.android.common.data.model.exercise.getExercisesForSetIndex
import com.everlog.android.common.data.model.exercise.getTotalSetsCount
import com.everlog.android.common.data.model.set.SetDto
import com.everlog.android.common.data.model.set.SetType
import com.everlog.android.common.data.model.set.clearWeight
import com.everlog.android.common.data.model.set.isComplete
import com.everlog.android.common.data.model.set.isRepBased
import com.everlog.android.common.data.model.set.isTimeBased
import com.everlog.android.common.data.model.set.updateWeight
import com.everlog.android.common.kotlin.NumberUtils
import com.everlog.android.common.kotlin.WeightUnit
import org.apache.commons.lang3.SerializationUtils
import java.util.Date

// How the exercise groups editor changes a group: sets by index across the exercises of a superset or circuit's round

// Keeps the exercises the new type allows: a super set two, single-exercise types one, the rest all of them
internal fun ExerciseGroupDto.changeSetType(type: SetType) {
    val keep = type.maxAllowedExercises().takeIf { it <= 2 }
    if (keep != null && keep >= 0 && keep < exercises.size) {
        exercises.subList(keep, exercises.size).clear()
    }
    this.type = type.name
}

internal fun ExerciseGroupDto.isWithOnlyOneExercise(): Boolean = exercises.size == 1

internal fun ExerciseGroupDto.setIsComplete(setIndex: Int): Boolean =
    getExercisesForSetIndex(setIndex).all { it.sets[setIndex].isComplete() }

internal fun ExerciseGroupDto.setComplete(setIndex: Int) {
    getExercisesForSetIndex(setIndex).forEach {
        val set = it.sets[setIndex]
        set.updateStartedDate(Date().time)
        set.updateCompletedDate(Date().time)
    }
}

internal fun ExerciseGroupDto.setClearCompletedDate(setIndex: Int) {
    getExercisesForSetIndex(setIndex).forEach { it.sets[setIndex].clearCompletedDate() }
}

internal fun ExerciseGroupDto.setDuplicate(setIndex: Int) {
    getExercisesForSetIndex(setIndex).forEach { it.duplicateSet(it.sets[setIndex]) }
}

// A new round, copying each exercise's last set without its dates
internal fun ExerciseGroupDto.setAdd() {
    exercises.forEach {
        val set = it.duplicatePreviousSet()
        set.clearCompletedDate()
        set.clearStartDate()
    }
}

internal fun ExerciseGroupDto.setForExercise(exercise: RoutineExerciseDto, setIndex: Int): SetDto = exercise.sets[setIndex]

internal fun ExerciseGroupDto.setUpdateWeightFromInput(exercise: RoutineExerciseDto, setIndex: Int, input: String, unit: WeightUnit): SetDto {
    val set = exercise.sets[setIndex]
    if (input.isEmpty()) {
        set.clearWeight()
    } else {
        set.updateWeight(NumberUtils.parseFloat(input), unit)
    }
    return set
}

internal fun ExerciseGroupDto.setUpdateRepsFromInput(exercise: RoutineExerciseDto, setIndex: Int, input: String, useTemplate: Boolean): SetDto {
    val value = NumberUtils.parseFloat(input).toInt()
    val set = exercise.sets[setIndex]
    when {
        !useTemplate && input.isEmpty() -> set.clearReps()
        !useTemplate -> set.updateReps(value)
        input.isEmpty() -> set.clearRequiredReps()
        else -> set.updateRequiredReps(value)
    }
    return set
}

internal fun ExerciseGroupDto.setUpdateTimeFromInput(exercise: RoutineExerciseDto, setIndex: Int, input: String, useTemplate: Boolean): SetDto {
    val value = NumberUtils.parseFloat(input).toInt()
    val set = exercise.sets[setIndex]
    when {
        !useTemplate && input.isEmpty() -> set.clearTime()
        !useTemplate -> {
            set.updateTimeSeconds(value)
            if (set.remainingTimeSeconds != null) {
                set.remainingTimeSeconds = value
            }
        }
        input.isEmpty() -> set.clearRequiredTime()
        else -> set.updateRequiredTimeSeconds(value)
    }
    return set
}

// Removes the round at [setIndex]. True when an exercise has no sets left, so the group goes.
internal fun ExerciseGroupDto.setDelete(setIndex: Int): Boolean {
    var groupEmpty = false
    getExercisesForSetIndex(setIndex).forEach {
        it.sets.removeAt(setIndex)
        if (it.sets.isEmpty()) {
            groupEmpty = true
        }
    }
    return groupEmpty
}

// Gives every exercise as many sets as the one with the most, copying each one's last set
internal fun ExerciseGroupDto.ensureEqualSets() {
    val maxSetsPerExercise = getTotalSetsCount()
    exercises.forEach {
        while (it.sets.size < maxSetsPerExercise) {
            it.duplicatePreviousSet()
        }
    }
}

// The exercise time all the group's sets share: 0 when none is set, -1 when they differ or mix with reps
internal fun ExerciseGroupDto.getCommonExerciseTime(useTemplate: Boolean): Int {
    var time: Int? = null
    exercises.forEach {
        val exerciseTime = it.getCommonExerciseTime(useTemplate)
        if (time == null) {
            time = exerciseTime
        } else if (time != exerciseTime) {
            return -1
        }
    }
    return time ?: 0
}

internal fun ExerciseGroupDto.setCommonSettings(exerciseTimeSeconds: Int, useTemplate: Boolean) {
    exercises.forEach { it.setCommonSettings(exerciseTimeSeconds, useTemplate) }
}

internal fun RoutineExerciseDto.duplicateSet(set: SetDto): SetDto {
    val copy = SerializationUtils.clone(set)
    sets.add(copy)
    return copy
}

// A group's exercises can have mismatched set counts, so this one may have no set left to copy even though the
// group as a whole does
internal fun RoutineExerciseDto.duplicatePreviousSet(): SetDto {
    val previous = sets.lastOrNull() ?: return SetDto().also { sets.add(it) }
    return duplicateSet(previous)
}

// 0 when no set has a time, -1 when the times differ or mix with reps
internal fun RoutineExerciseDto.getCommonExerciseTime(useTemplate: Boolean): Int {
    var time = 0
    var foundRepBasedSet = false
    sets.forEach {
        val setTime = if (!useTemplate) it.getTimeSeconds() else it.getRequiredTimeSeconds()
        if (it.isTimeBased()) {
            if (time == 0) {
                time = setTime
            } else if (time != setTime) {
                return -1
            }
        } else if (it.isRepBased()) {
            foundRepBasedSet = true
        }
    }
    return if (time > 0 && foundRepBasedSet) -1 else time
}

// Sets every set's time to [exerciseTimeSeconds], or clears it from the sets that had one when it's 0
internal fun RoutineExerciseDto.setCommonSettings(exerciseTimeSeconds: Int, useTemplate: Boolean) {
    sets.forEach {
        val hadTime = if (!useTemplate) it.isTimeEntered() else it.isRequiredTimeEntered()
        if (exerciseTimeSeconds > 0 || (exerciseTimeSeconds == 0 && hadTime)) {
            if (!useTemplate) it.updateTimeSeconds(exerciseTimeSeconds) else it.updateRequiredTimeSeconds(exerciseTimeSeconds)
        }
    }
}
