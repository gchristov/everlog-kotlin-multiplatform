package com.everlog.android.common.data.model

import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.common.data.model.exercise.ExerciseGroupDto
import com.everlog.android.common.data.model.exercise.clearPerformedStats
import com.everlog.android.common.data.model.exercise.convertPerformedStats
import com.everlog.android.common.data.model.exercise.getExerciseUuids
import com.everlog.android.common.data.model.exercise.getTotalSetsCount
import com.everlog.android.common.data.model.exercise.resolveExercises
import com.everlog.android.common.data.model.exercise.updateExercise
import com.everlog.android.common.firebase.FirestoreFields
import com.everlog.android.common.kotlin.timeOfDayMessage
import java.io.Serializable
import java.util.*

data class RoutineDto(

        var uuid: String? = null,
        var name: String? = null,
        var exerciseGroups: MutableList<ExerciseGroupDto> = ArrayList(),
        var createdDate: Long = 0

) : Serializable, FirestoreDto {

    companion object {

        @JvmStatic
        fun buildEmptyWorkout(): RoutineDto {
            val routine = RoutineDto()
            routine.setCreatedDateAsDate(Date())
            routine.uuid = UUID.randomUUID().toString()
            routine.name = Date().timeOfDayMessage() + " Workout"
            return routine
        }
    }

    override fun documentId(): String {
        return uuid!!
    }

    override fun asMap(): MutableMap<String, Any?> {
        val map: MutableMap<String, Any?> = HashMap()
        map[FirestoreFields.UUID] = uuid
        val list: MutableList<Map<String, Any?>> = ArrayList()
        for (setGroup in exerciseGroups) {
            list.add(setGroup.asMap())
        }
        map["exerciseGroups"] = list
        map[FirestoreFields.NAME] = name
        map[FirestoreFields.CREATED_DATE] = createdDate
        return map
    }

    fun getRestTimeSeconds(): Int {
        if (canBePerformed()) {
            return exerciseGroups.first().restTimeSeconds
        }
        return -1
    }

    fun getCreatedDateAsDate(): Date? {
        return Date(createdDate)
    }

    fun setCreatedDateAsDate(createdDate: Date) {
        this.createdDate = createdDate.time
    }

    fun getTotalSets(): Int {
        var count = 0
        exerciseGroups.forEach {
            count += it.getTotalSetsCount()
        }
        return count
    }

    fun getTotalExercises(): Int {
        var count = 0
        exerciseGroups.forEach {
            count += it.exercises.size
        }
        return count
    }

    fun canBePerformed(): Boolean {
        return getTotalExercises() > 0
    }

    /**
     * @return true if the exercise has been found and changed in this routine.
     */
    fun updateExercise(exercise: ExerciseDto?): Boolean {
        var updated = false
        exerciseGroups.forEach {
            if (it.updateExercise(exercise!!)) {
                updated = true
            }
        }
        return updated
    }

    fun clearPerformedStats() {
        exerciseGroups.forEach {
            it.clearPerformedStats()
        }
    }

    fun getExerciseUuids(): Set<String> {
        val uuids = HashSet<String>()
        exerciseGroups.forEach {
            uuids.addAll(it.getExerciseUuids())
        }
        return uuids
    }

    fun resolveExercises(exerciseMap: Map<String, ExerciseDto>) {
        exerciseGroups.forEach {
            it.resolveExercises(exerciseMap)
        }
    }

    fun convertPerformedStats() {
        exerciseGroups.forEach {
            it.convertPerformedStats()
        }
    }
}