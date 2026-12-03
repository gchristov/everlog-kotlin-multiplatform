package com.everlog.android.workout.setsuggestions

import android.content.Context
import android.content.Intent
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.everlog.android.common.kotlin.AppBroadcasts
import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.settings.data.MuscleGoal
import com.everlog.android.settings.data.UserSettings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class RealSetSuggestionsSettings(context: Context, private val settings: UserSettings) : SetSuggestionsSettings {
    private val context = context.applicationContext

    override fun muscleGoal(): MuscleGoal = settings.muscleGoal()

    override fun setMuscleGoal(goal: MuscleGoal) {
        settings.setMuscleGoal(goal)
        // As the Settings screen does, so open screens show the new value
        LocalBroadcastManager.getInstance(context).sendBroadcast(Intent(AppBroadcasts.PREFERENCES_CHANGED))
    }

    override fun weightUnit(): WeightUnit = settings.weightUnit()
}
