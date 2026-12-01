package com.everlog.android.common.navigation

import android.content.Intent
import com.everlog.android.common.data.model.exercise.ExerciseDto
import com.everlog.android.common.data.model.exercise.ExerciseGroupDto

// Which tab an exercise's details open on
enum class ExerciseTab {
    Info,
    History,
}

data class ExerciseDetails(val exercise: ExerciseDto, val tab: ExerciseTab = ExerciseTab.Info) : Destination

// The exercise library to browse, handing nothing back
data object ExerciseLibrary : Destination

// Picks exercises, handed back as exercise groups
data object ExercisePicker : ResultDestination<List<ExerciseGroupDto>>, ScreenResult<List<ExerciseGroupDto>> {
    override val screenResult get() = this

    override val requestCode = 1

    override fun read(data: Intent?): List<ExerciseGroupDto>? = data.serializable(NavigationExtras.EXERCISE_GROUPS)
}
