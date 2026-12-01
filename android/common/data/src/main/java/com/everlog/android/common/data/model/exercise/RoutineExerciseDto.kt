package com.everlog.android.common.data.model.exercise

import com.everlog.android.common.data.model.FirestoreDto
import com.everlog.android.common.data.model.set.SetDto
import com.everlog.android.common.firebase.FirestoreFields
import com.everlog.android.common.kotlin.WeightUnit
import org.apache.commons.lang3.SerializationUtils
import java.io.Serializable
import java.util.*

data class RoutineExerciseDto(

        var uuid: String? = null,
        var exercise: ExerciseDto? = null,
        var sets: MutableList<SetDto> = ArrayList()

) : Serializable, FirestoreDto {

    companion object {

        @JvmStatic
        fun buildRoutineExercise(exercise: ExerciseDto): RoutineExerciseDto {
            val routineExercise = RoutineExerciseDto(UUID.randomUUID().toString(), exercise)
            // Add default sets to exercise
            val setCount = 1
            for (j in 0 until setCount) {
                routineExercise.sets.add(SetDto())
            }
            return routineExercise
        }
    }

    override fun documentId(): String {
        return uuid!!
    }

    override fun asMap(): MutableMap<String, Any?> {
        val map: MutableMap<String, Any?> = HashMap()
        map[FirestoreFields.UUID] = uuid
        map["exercise"] = exercise?.asMap()
        map["sets"] = FirestoreDto.asMappedList(sets)
        return map
    }

    fun modifyWeight(offset: Float, setIndex: Int, unit: WeightUnit) {
        val set: SetDto = sets[setIndex]
        if (set.getWeight(unit) + offset <= 0) {
            if (!set.isWeightEntered() && offset > 0) {
                set.updateWeight(1f, unit)
            } else {
                set.clearWeight()
            }
        } else {
            set.updateWeight(set.getWeight(unit) + offset, unit)
        }
    }

    fun modifyReps(offset: Int, setIndex: Int) {
        val set: SetDto = sets[setIndex]
        if (set.getReps() + offset <= 0) {
            if (!set.isRepsEntered() && offset > 0) {
                set.updateReps(1)
            } else {
                set.clearReps()
            }
        } else {
            set.updateReps(set.getReps() + offset)
        }
    }

    fun duplicateSet(set: SetDto): SetDto {
        val copy = SerializationUtils.clone(set)
        sets.add(copy)
        return copy
    }

    fun duplicatePreviousSet(): SetDto {
        // A group's exercises can have mismatched set counts (see ExerciseGroupDto.getTotalSetsCount),
        // so this exercise may have no sets left to duplicate even though the group as a whole does.
        val previous = sets.lastOrNull() ?: return addNewSet()
        return duplicateSet(previous)
    }

    fun addNewSet(): SetDto {
        val set = SetDto()
        sets.add(set)
        return set
    }

    fun getSetsWithData(): List<SetDto> {
        return sets.filter { !it.isWithoutData() }
    }

    fun getName(): String? {
        return exercise!!.name
    }

    fun getCategory(): String? {
        return exercise!!.category
    }

    fun isLowerBody(): Boolean {
        return exercise!!.isLowerBody()
    }

    fun resolveExercise(exerciseMap: Map<String, ExerciseDto>) {
        exercise?.uuid?.let { uuid ->
            exerciseMap[uuid]?.let { resolvedExercise ->
                // Overwrite the local instance with the latest data from the store
                this.exercise = resolvedExercise
            }
        }
    }

    fun clearPerformedStats() {
        sets.forEach {
            it.clearPerformedStats()
        }
    }

    fun convertPerformedStats() {
        sets.forEach {
            it.convertPerformedStats()
        }
    }

    fun getTotalWeight(unit: WeightUnit): Float {
        var weight = 0f
        sets.forEach {
            if (it.isWeightEntered()) {
                weight += if (it.isRepsEntered()) {
                    it.getReps() * it.getWeight(unit)
                } else {
                    it.getWeight(unit)
                }
            }
        }
        return weight
    }

    fun getTotalReps(): Int {
        var reps = 0
        sets.forEach {
            if (it.isRepsEntered()) {
                reps += it.getReps()
            }
        }
        return reps
    }

    fun getTotalTimeSeconds(): Int {
        var timeSeconds = 0
        sets.forEach {
            if (it.isTimeBased()) {
                timeSeconds += it.getTimeSeconds()
            }
        }
        return timeSeconds
    }

    fun getBestSet(compareWeight: Boolean): SetDto {
        var bestSet = if (sets.isNotEmpty()) sets.first() else null
        sets.forEach {
            if (it.isBetterThan(bestSet, compareWeight)) {
                bestSet = it
            }
        }
        return bestSet ?: SetDto()
    }

    // Exercise time

    /**
     * Returns -1 if the exercise times are mixed, 0 if nothing set and the value otherwise
     */
    fun getCommonExerciseTime(useTemplate: Boolean): Int {
        var time = 0
        var foundRepBasedSet = false
        sets.forEach {
            if (it.isTimeBased()) {
                if (time == 0) {
                    // Initial state
                    time = if (!useTemplate) it.getTimeSeconds() else it.getRequiredTimeSeconds()
                } else if (time != if (!useTemplate) it.getTimeSeconds() else it.getRequiredTimeSeconds()) {
                    // Safely return -1 if content is mixed
                    return -1
                }
            } else if (it.isRepBased()) {
                // Keep track of rep-based sets
                foundRepBasedSet = true
            }
        }
        if (time > 0 && foundRepBasedSet) {
            // Mixed set content detected
            return -1
        }
        return time
    }

    fun setCommonSettings(exerciseTimeSeconds: Int, useTemplate: Boolean) {
        sets.forEach {
            if (
                exerciseTimeSeconds > 0 // Time was set
                || (exerciseTimeSeconds == 0 && (if (!useTemplate) it.isTimeEntered() else it.isRequiredTimeEntered())) // Time was cleared
            ) {
                if (!useTemplate) it.updateTimeSeconds(exerciseTimeSeconds) else it.updateRequiredTimeSeconds(exerciseTimeSeconds)
            }
        }
    }
}