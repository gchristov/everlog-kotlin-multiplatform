package com.everlog.android.exercise.data.navigation

import com.everlog.android.common.navigation.Destination
import com.everlog.android.exercise.data.model.ExerciseDto

// The exercise screens other features open
sealed interface ExerciseDestination : Destination

// Which tab an exercise's details open on
enum class ExerciseTab {
    Info,
    History,
}

data class ExerciseDetails(val exercise: ExerciseDto, val tab: ExerciseTab = ExerciseTab.Info) : ExerciseDestination
