package com.everlog.android.common.data.model.workout

import com.everlog.android.common.data.model.FirestoreDto
import com.everlog.android.common.data.model.RoutineDto
import com.everlog.android.common.data.model.exercise.ExerciseGroupDto
import com.everlog.android.common.firebase.FirestoreFields
import com.everlog.android.common.kotlin.toDayOfMonthWithMonthOnlyTimestamp
import com.everlog.android.common.kotlin.toDayOfMonthWithNoHourTimestamp
import com.everlog.android.common.kotlin.toDayOfMonthWithYearOnlyTimestamp
import org.threeten.bp.Instant
import org.threeten.bp.ZoneId
import java.io.Serializable
import java.util.*
import kotlin.collections.ArrayList

data class WorkoutDto(

        var uuid: String? = null,
        var routine: RoutineDto? = null,
        var createdDate: Long = 0,
        var completedDate: Long = 0,
        var fromRoutine: Boolean = false,
        var note: String? = null

) : Serializable, FirestoreDto {

    override fun documentId(): String {
        return uuid!!
    }

    override fun asMap(): MutableMap<String, Any?> {
        val map: MutableMap<String, Any?> = HashMap()
        map[FirestoreFields.UUID] = uuid
        map["completedDate"] = completedDate
        map["routine"] = routine?.asMap()
        map[FirestoreFields.CREATED_DATE] = createdDate
        map["fromRoutine"] = fromRoutine
        map["note"] = note
        return map
    }

    // Accessors until the workout has a mapper. Its derived values and rules are in workout:data.

    fun getCreatedDateAsDate(): Date {
        return Date(createdDate)
    }

    fun setCreatedDateAsDate(createdDate: Date) {
        this.createdDate = createdDate.time
    }

    fun getCompletedDateAsDate(): Date {
        return Date(completedDate)
    }

    fun getName(): String? {
        return routine?.name
    }

    fun setName(name: String) {
        routine?.name = name
    }

    fun getExerciseGroups(): List<ExerciseGroupDto> {
        return routine?.exerciseGroups ?: ArrayList()
    }

    fun setExerciseGroups(groups: MutableList<ExerciseGroupDto>) {
        routine?.exerciseGroups = groups
    }

    // The chart's buckets, read by common:mvp's BaseStatsController until it moves to statistics:ui

    fun getMonth(): Int {
        return Instant.ofEpochMilli(completedDate).atZone(ZoneId.systemDefault()).toLocalDate().monthValue
    }

    fun getYear(): Int {
        return Instant.ofEpochMilli(completedDate).atZone(ZoneId.systemDefault()).toLocalDate().year
    }

    fun getCompletedDateWithNoHourTimestamp(): Long {
        return getCompletedDateAsDate().toDayOfMonthWithNoHourTimestamp()
    }

    fun getCompletedDateWithMonthOnlyTimestamp(): Long {
        return getCompletedDateAsDate().toDayOfMonthWithMonthOnlyTimestamp()
    }

    fun getCompletedDateWithYearOnlyTimestamp(): Long {
        return getCompletedDateAsDate().toDayOfMonthWithYearOnlyTimestamp()
    }
}
