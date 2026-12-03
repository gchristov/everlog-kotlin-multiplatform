package com.everlog.android.settings.data

import com.everlog.android.auth.data.SignOutHook
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

// The user's settings go back to their defaults
@ContributesIntoSet(AppScope::class)
@Inject
class SettingsSignOutHook(private val settings: RealUserSettings) : SignOutHook {
    override fun onSignedOut() {
        settings.clearUserPreferences()
    }
}
