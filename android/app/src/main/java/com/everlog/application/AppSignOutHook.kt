package com.everlog.application

import com.everlog.android.datasync.DataSync
import com.everlog.android.auth.data.SignOutHook
import com.everlog.managers.apprate.AppLaunchManager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

// What the app itself keeps of the signed-in user: DataSync's state and the launch counters' user data
@ContributesIntoSet(AppScope::class)
@Inject
class AppSignOutHook(private val dataSync: DataSync) : SignOutHook {
    override fun onSignedOut() {
        dataSync.signOut()
        AppLaunchManager.manager.clearAppUserData()
    }
}
