package com.everlog.android.workout.data.domain

// Sets ticked so far. Each exercise in a super set counts separately.
fun Workout.completedSets(): Int = groups.sumOf { group ->
    group.exercises.sumOf { exercise -> exercise.sets.count { (it.completedDate ?: 0) > 0 } }
}
