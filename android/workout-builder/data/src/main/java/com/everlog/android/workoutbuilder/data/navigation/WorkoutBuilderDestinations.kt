package com.everlog.android.workoutbuilder.data.navigation

import android.content.Intent
import com.everlog.android.common.navigation.Destination
import com.everlog.android.common.navigation.NavigationExtras
import com.everlog.android.common.navigation.ResultDestination
import com.everlog.android.common.navigation.ScreenResult
import com.everlog.android.common.navigation.serializable
import com.everlog.android.workoutbuilder.data.domain.ExerciseGroup
import com.everlog.android.workoutbuilder.data.domain.toExerciseGroups
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.android.workoutbuilder.data.model.SetType

// The screens other features open to pick or edit a workout's exercises
sealed interface WorkoutBuilderDestination : Destination

// Picks exercises, handed back as exercise groups
data object ExercisePicker : ResultDestination<List<ExerciseGroup>>, ScreenResult<List<ExerciseGroup>>, WorkoutBuilderDestination {
    override val screenResult get() = this

    override val requestCode = 1

    // The screens hand back the groups as stored
    override fun read(data: Intent?): List<ExerciseGroup>? =
        data.serializable<List<ExerciseGroupDto>>(NavigationExtras.EXERCISE_GROUPS)?.toExerciseGroups()
}

// The old exercise groups editor, for a finished workout's exercises
data class ExerciseGroupsEditor(val groups: List<ExerciseGroup>) : ResultDestination<List<ExerciseGroup>>, WorkoutBuilderDestination {
    override val screenResult get() = Companion

    companion object : ScreenResult<List<ExerciseGroup>> {
        override val requestCode = 7

        override fun read(data: Intent?): List<ExerciseGroup>? =
            data.serializable<List<ExerciseGroupDto>>(NavigationExtras.EXERCISE_GROUPS)?.toExerciseGroups()
    }
}

// The set type for [exerciseCount] exercises: some types need more than one
data class SetTypePicker(val exerciseCount: Int) : ResultDestination<SetType>, WorkoutBuilderDestination {
    override val screenResult get() = Companion

    companion object : ScreenResult<SetType> {
        override val requestCode = 3

        override fun read(data: Intent?): SetType? = data.serializable(NavigationExtras.SET_TYPE)
    }
}
