package com.everlog.android.reminder.data

import com.everlog.android.auth.data.UserSession
import com.everlog.android.common.kotlin.AppVisibilityHook
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

// No reminder while the app is open; leaving it counts as the user's last activity, which the reminder goes by
@ContributesIntoSet(AppScope::class)
@Inject
class ReminderVisibilityHook(
    private val reminders: UsageReminders,
    private val session: UserSession,
) : AppVisibilityHook {

    override fun onForeground() = reminders.cancel()

    override fun onBackground() {
        if (session.user() != null) reminders.schedule()
    }
}
