package com.everlog.application

import com.everlog.android.auth.data.SignOutHook
import com.everlog.data.datastores.AppDatastore
import com.everlog.data.sync.AppDataSync
import com.everlog.managers.apprate.AppLaunchManager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

// What the app itself keeps of the signed-in user: the user store, DataSync's state and the launch counters' user data
@ContributesIntoSet(AppScope::class)
@Inject
class AppSignOutHook : SignOutHook {
    override fun onSignedOut() {
        AppDatastore.destroyUserStore()
        AppDataSync.instance.signOut()
        AppLaunchManager.manager.clearAppUserData()
    }
}
