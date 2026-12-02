package com.everlog.android.workout.data.model.ongoing

import com.everlog.android.exercise.data.model.ExerciseDto

// The workout in progress as it's saved on the phone, as JSON (Gson). The field names are the format, which older
// app versions wrote too, so they mustn't change. Gson skips the constructor, so anything missing is null.

class OngoingWorkoutJson(
    val uuid: String? = null,
    // The template it was started from, which holds the workout's name and exercises
    val routine: OngoingTemplateJson? = null,
    val createdDate: Long? = null,
    val completedDate: Long? = null,
    val fromRoutine: Boolean? = null,
    val note: String? = null,
)

class OngoingTemplateJson(
    val uuid: String? = null,
    val name: String? = null,
    val exerciseGroups: List<OngoingGroupJson>? = null,
    val createdDate: Long? = null,
)

class OngoingGroupJson(
    val uuid: String? = null,
    val type: String? = null,
    val exercises: List<OngoingExerciseJson>? = null,
    val restTimeSeconds: Int? = null,
)

class OngoingExerciseJson(
    val uuid: String? = null,
    val exercise: ExerciseDto? = null,
    val sets: List<OngoingSetJson>? = null,
)

class OngoingSetJson(
    val startedDate: Long? = null,
    val completedDate: Long? = null,
    val requiredReps: Int? = null,
    val reps: Int? = null,
    // In kg. Older versions saved a missing weight as -1.
    val weight: Float? = null,
    val requiredTimeSeconds: Int? = null,
    val timeSeconds: Int? = null,
    // Deleted from one exercise in a superset or circuit's round, kept so the round's other sets still line up
    val removed: Boolean? = null,
    // The values filled in from history, weight in kg, shown as suggestions until they're changed or the set done
    val suggestedWeight: Float? = null,
    val suggestedReps: Int? = null,
    val suggestedTimeSeconds: Int? = null,
)
