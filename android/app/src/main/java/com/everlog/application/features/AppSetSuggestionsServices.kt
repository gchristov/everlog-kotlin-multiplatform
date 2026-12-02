package com.everlog.application.features

import android.content.Context
import android.content.Intent
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.common.kotlin.AppBroadcasts
import com.everlog.android.settings.data.MuscleGoal
import com.everlog.android.workout.WorkoutScreenNames
import com.everlog.android.workout.setsuggestions.SetSuggestionsAnalytics
import com.everlog.android.workout.setsuggestions.SetSuggestionsSettings
import com.everlog.application.EverlogApplication
import com.everlog.managers.analytics.AnalyticsManager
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
        AnalyticsManager.manager.settingsMuscleGoalModified(goal)
    }

    override fun weightUnit(): WeightUnit = EverlogApplication.graph.userSettings.weightUnit()
}

@ContributesBinding(AppScope::class)
@Inject
class AppSetSuggestionsAnalytics : SetSuggestionsAnalytics {
    override fun screenViewed() = AnalyticsManager.manager.screenName(WorkoutScreenNames.SET_SUGGESTIONS)

    override fun howOpened() = AnalyticsManager.manager.setSuggestionsHowOpened()
}
