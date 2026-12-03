package com.everlog.android.home.data

import com.everlog.android.auth.data.SignOutHook
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

// The next user sees Home's notification and an app update afresh
@ContributesIntoSet(AppScope::class)
@Inject
class HomeSignOutHook(
    private val notifications: HomeNotifications,
    private val updateCooldown: AppUpdateCooldown,
) : SignOutHook {
    override fun onSignedOut() {
        notifications.clear()
        updateCooldown.clear()
    }
}
