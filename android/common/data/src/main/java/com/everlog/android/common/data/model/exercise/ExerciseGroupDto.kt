package com.everlog.android.common.data.model.exercise

import com.everlog.android.common.data.model.FirestoreDto
import com.everlog.android.common.data.model.set.SetDto
import com.everlog.android.common.data.model.set.SetType
import com.everlog.android.common.data.model.set.clearWeight
import com.everlog.android.common.data.model.set.isComplete
import com.everlog.android.common.data.model.set.updateWeight
import com.everlog.android.common.firebase.FirestoreFields
import com.everlog.android.common.kotlin.NumberUtils
import com.everlog.android.common.kotlin.WeightUnit
import java.io.Serializable
import java.util.*
import kotlin.collections.ArrayList
import kotlin.math.max

data class ExerciseGroupDto (

        var uuid: String? = null,
        var type: String? = null,
        var exercises: MutableList<RoutineExerciseDto> = ArrayList(),
        var restTimeSeconds: Int = DEFAULT_REST_TIME_SECONDS

) : Serializable, FirestoreDto {

    companion object {
        const val DEFAULT_REST_TIME_SECONDS = 60

        @JvmStatic
        fun buildDefault(type: SetType): ExerciseGroupDto {
            val group = ExerciseGroupDto()
            group.uuid = UUID.randomUUID().toString()
            group.type = type.name
            return group
        }
    }

    override fun documentId(): String {
        return uuid!!
    }

    override fun asMap(): MutableMap<String, Any?> {
        val map: MutableMap<String, Any?> = HashMap()
        map[FirestoreFields.UUID] = uuid
        map[FirestoreFields.TYPE] = type
        map["exercises"] = FirestoreDto.asMappedList(exercises)
        map["restTimeSeconds"] = restTimeSeconds
        return map
    }

    fun getSetType(): SetType {
        return SetType.valueOf(type!!)
    }

    fun changeSetType(type: SetType) {
        var startIndex = type.maxAllowedExercises()
        if (startIndex > 2) {
            startIndex = -1
        }
        if (startIndex >= 0) {
            val toRemove: MutableList<RoutineExerciseDto> = ArrayList()
            for (i in startIndex until exercises.size) {
                toRemove.add(exercises[i])
            }
            toRemove.forEach {
                exercises.remove(it)
            }
        }
        this.type = type.name
    }

    /**
     * Returns -1 if the exercise times are mixed, 0 if nothing set and the value otherwise
     */
    fun getCommonExerciseTime(useTemplate: Boolean): Int {
        var time: Int? = null
        exercises.forEach {
            if (time == null) {
                // Initial state
                time = it.getCommonExerciseTime(useTemplate)
            } else if (time != it.getCommonExerciseTime(useTemplate)) {
                // Safely return -1 if content is mixed
                return -1
            }
        }
        return time ?: 0
    }

    fun setCommonSettings(exerciseTimeSeconds: Int, useTemplate: Boolean) {
        exercises.forEach {
            it.setCommonSettings(exerciseTimeSeconds, useTemplate)
        }
    }

    fun isWithOnlyOneExercise(): Boolean {
        return exercises.size == 1
    }

    fun getTotalSetsCount(): Int {
        var sets = 0
        exercises.forEach {
            sets = max(sets, it.sets.size)
        }
        return sets
    }

    fun getExercisesForSetIndex(setIndex: Int): List<RoutineExerciseDto> {
        return exercises.filter { setIndex >= 0 && setIndex < it.sets.size }
    }

    fun setIsComplete(setIndex: Int): Boolean {
        getExercisesForSetIndex(setIndex).forEach {
            if (!it.sets[setIndex].isComplete()) {
                return false
            }
        }
        return true
    }

    fun setComplete(setIndex: Int) {
        getExercisesForSetIndex(setIndex).forEach {
            val set = it.sets[setIndex]
            set.updateStartedDate(Date().time)
            set.updateCompletedDate(Date().time)
        }
    }

    fun setClearCompletedDate(setIndex: Int) {
        getExercisesForSetIndex(setIndex).forEach {
            it.sets[setIndex].clearCompletedDate()
        }
    }

    fun setDuplicate(setIndex: Int) {
        getExercisesForSetIndex(setIndex).forEach {
            val set = it.sets[setIndex]
            it.duplicateSet(set)
        }
    }

    fun setAdd() {
        exercises.forEach {
            val set = it.duplicatePreviousSet()
            set.clearCompletedDate()
            set.clearStartDate()
        }
    }

    fun setForExercise(exercise: RoutineExerciseDto, setIndex: Int): SetDto {
        return exercise.sets[setIndex]
    }

    fun setUpdateWeightFromInput(exercise: RoutineExerciseDto,
                                 setIndex: Int,
                                 input: String,
                                 unit: WeightUnit): SetDto {
        val value = NumberUtils.parseFloat(input)
        val set = exercise.sets[setIndex]
        if (input.isEmpty()) {
            set.clearWeight()
        } else {
            set.updateWeight(value, unit)
        }
        return set
    }

    fun setUpdateRepsFromInput(exercise: RoutineExerciseDto,
                               setIndex: Int,
                               input: String,
                               useTemplate: Boolean): SetDto {
        val value = NumberUtils.parseFloat(input).toInt()
        val set = exercise.sets[setIndex]
        if (!useTemplate) {
            if (input.isEmpty()) {
                set.clearReps()
            } else {
                set.updateReps(value)
            }
        } else {
            if (input.isEmpty()) {
                set.clearRequiredReps()
            } else {
                set.updateRequiredReps(value)
            }
        }
        return set
    }

    fun setUpdateTimeFromInput(exercise: RoutineExerciseDto,
                               setIndex: Int,
                               input: String,
                               useTemplate: Boolean): SetDto {
        val value = NumberUtils.parseFloat(input).toInt()
        val set = exercise.sets[setIndex]
        if (!useTemplate) {
            if (input.isEmpty()) {
                set.clearTime()
            } else {
                set.updateTimeSeconds(value)
                if (set.remainingTimeSeconds != null) {
                    set.remainingTimeSeconds = value
                }
            }
        } else {
            if (input.isEmpty()) {
                set.clearRequiredTime()
            } else {
                set.updateRequiredTimeSeconds(value)
            }
        }
        return set
    }

    /**
     * @return true if the group has no more sets
     */
    fun setDelete(setIndex: Int): Boolean {
        var groupEmpty = false
        getExercisesForSetIndex(setIndex).forEach {
            it.sets.removeAt(setIndex)
            if (it.sets.isEmpty()) {
                groupEmpty = true
            }
        }
        return groupEmpty
    }

    /**
     * @param setType if specified, checks the set type of this group against setType first, returning null if they don't match
     * @return list of routine exercises from this group that match
     */
    fun findExercise(exercise: ExerciseDto, setType: String?): List<RoutineExerciseDto>? {
        var results: ArrayList<RoutineExerciseDto>? = null
        if (setType == null || setType.equals(type, ignoreCase = true)) {
            // If a type is specified, make sure they match
            exercises.forEach {
                if (it.exercise?.uuid == exercise.uuid) {
                    if (results == null) results = ArrayList()
                    results?.add(it)
                }
            }
        }
        return results
    }

    /**
     * @return true if the exercise has been found and changed in this routine.
     */
    fun updateExercise(exercise: ExerciseDto): Boolean {
        var updated = false
        exercises.forEach {
            if (it.exercise?.uuid == exercise.uuid) {
                it.exercise = exercise
                updated = true
            }
        }
        return updated
    }

    fun getExerciseUuids(): Set<String> {
        val uuids = HashSet<String>()
        exercises.forEach {
            it.exercise?.uuid?.let { uuid -> uuids.add(uuid) }
        }
        return uuids
    }

    fun resolveExercises(exerciseMap: Map<String, ExerciseDto>) {
        exercises.forEach {
            it.resolveExercise(exerciseMap)
        }
    }

//    fun updateExercise(exercise: RoutineExerciseDto, setTargetLevel: SetTargetLevel) {
//        for (i in exercises.indices) {
//            val groupExercise = exercises[i]
//            if (groupExercise.uuid == exercise.uuid) {
//                exercises[i] = exercise
//            } else if (setTargetLevel != SetTargetLevel.EXERCISE) {
//                // Copy over sets based on target level
//                val clonedSets: MutableList<SetDto> = ArrayList()
//                for (set in exercise.sets) {
//                    clonedSets.add(SerializationUtils.clone(set))
//                }
//                groupExercise.sets = clonedSets
//            }
//        }
//    }

    fun clearPerformedStats() {
        exercises.forEach {
            it.clearPerformedStats()
        }
    }

    fun convertPerformedStats() {
        exercises.forEach {
            it.convertPerformedStats()
        }
    }

    /**
     * Makes all exercises have the same number of sets as the exercise with the most sets, duplicating them all
     */
    fun ensureEqualSets() {
        val maxSetsPerExercise = getTotalSetsCount()
        exercises.forEach {
            while (it.sets.size < maxSetsPerExercise) {
                it.duplicatePreviousSet()
            }
        }
    }
}