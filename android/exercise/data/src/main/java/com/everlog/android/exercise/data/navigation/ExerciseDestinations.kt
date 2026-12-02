package com.everlog.android.exercise.data.navigation

import com.everlog.android.common.navigation.Destination
import com.everlog.android.exercise.data.domain.Exercise

// The exercise screens other features open
sealed interface ExerciseDestination : Destination

// Which tab an exercise's details open on
enum class ExerciseTab {
    Info,
    History,
}

data class ExerciseDetails(val exercise: Exercise, val tab: ExerciseTab = ExerciseTab.Info) : ExerciseDestination
