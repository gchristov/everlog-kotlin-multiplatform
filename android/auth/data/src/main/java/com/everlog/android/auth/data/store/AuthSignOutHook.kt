package com.everlog.android.auth.data.store

import com.everlog.android.auth.data.SignOutHook
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

// The device store stops listening
@ContributesIntoSet(AppScope::class)
@Inject
class AuthSignOutHook : SignOutHook {
    override fun onSignedOut() {
        AuthStores.destroy()
    }
}
