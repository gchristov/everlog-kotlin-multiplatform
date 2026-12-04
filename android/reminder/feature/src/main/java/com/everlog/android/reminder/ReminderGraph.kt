package com.everlog.android.reminder

import com.everlog.android.common.remoteconfig.RemoteConfig
import com.everlog.android.reminder.data.UsageReminders
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo

// What the reminder's receiver gets from the app's graph, through appGraph<ReminderGraph>()
@ContributesTo(AppScope::class)
interface ReminderGraph {
    val usageReminders: UsageReminders

    val remoteConfig: RemoteConfig
}
