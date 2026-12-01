package com.everlog.android.exercise.data.navigation

import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.common.navigation.Destination

// The exercise screens other features open
sealed interface ExerciseDestination : Destination

// Which tab an exercise's details open on
enum class ExerciseTab {
    Info,
    History,
}

data class ExerciseDetails(val exercise: ExerciseDto, val tab: ExerciseTab = ExerciseTab.Info) : ExerciseDestination
