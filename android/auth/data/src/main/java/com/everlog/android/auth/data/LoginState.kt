package com.everlog.android.auth.data

import com.everlog.android.common.persistence.PreferencesManager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

// Whether someone finished signing in on this phone: Firebase's own session can outlive it, e.g. when the app closed
// part way through. Kept under the key it has always had, so whoever is signed in stays signed in.
@SingleIn(AppScope::class)
@Inject
class LoginState : PreferencesManager() {

    fun loggedIn(): Boolean = getPreference(KEY, false)

    fun setLoggedIn(value: Boolean) = savePreference(value, KEY)

    private companion object {
        const val KEY = "LOGGED_IN"
    }
}
