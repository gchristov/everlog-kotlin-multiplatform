package com.everlog.android.onboarding

import android.content.Context
import android.content.Intent
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.everlog.android.common.analytics.Analytics
import com.everlog.android.common.kotlin.AppBroadcasts
import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.settings.data.UserSettings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class RealOnboardingSettings(
    context: Context,
    private val settings: UserSettings,
    private val analytics: Analytics,
) : OnboardingSettings {
    private val context = context.applicationContext

    override fun setWeightUnit(unit: WeightUnit) {
        if (settings.weightUnit() == unit) return
        settings.setWeightUnit(unit)
        notifyChanged()
        analytics.log("settings_weight_unit_modified", "value" to unit.name)
    }

    override fun setWeeklyWorkoutsGoal(count: Int) {
        if (settings.weeklyWorkoutsGoal() == count) return
        settings.setWeeklyWorkoutsGoal(count)
        notifyChanged()
        analytics.log("settings_weekly_goal_modified", "value" to count)
    }

    // As the Settings screen does, so open screens show the new value
    private fun notifyChanged() {
        LocalBroadcastManager.getInstance(context).sendBroadcast(Intent(AppBroadcasts.PREFERENCES_CHANGED))
    }
}
