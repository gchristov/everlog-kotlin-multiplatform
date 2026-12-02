package com.everlog.application.features

import android.content.Context
import android.content.Intent
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.common.kotlin.AppBroadcasts
import com.everlog.android.settings.data.MuscleGoal
import com.everlog.android.workout.setsuggestions.SetSuggestionsSettings
import com.everlog.application.EverlogApplication
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class AppSetSuggestionsSettings(context: Context) : SetSuggestionsSettings {
    private val context = context.applicationContext

    override fun muscleGoal(): MuscleGoal = EverlogApplication.graph.userSettings.muscleGoal()

    override fun setMuscleGoal(goal: MuscleGoal) {
        EverlogApplication.graph.userSettings.setMuscleGoal(goal)
        // As the Settings screen does, so open screens show the new value
        LocalBroadcastManager.getInstance(context).sendBroadcast(Intent(AppBroadcasts.PREFERENCES_CHANGED))
    }

    override fun weightUnit(): WeightUnit = EverlogApplication.graph.userSettings.weightUnit()
}
