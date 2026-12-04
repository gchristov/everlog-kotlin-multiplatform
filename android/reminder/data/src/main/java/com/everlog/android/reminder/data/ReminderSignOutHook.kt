package com.everlog.android.reminder.data

import com.everlog.android.auth.data.SignOutHook
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

// The next user's launches and last activity are their own
@ContributesIntoSet(AppScope::class)
@Inject
class ReminderSignOutHook(private val launches: AppLaunches) : SignOutHook {
    override fun onSignedOut() = launches.clear()
}
