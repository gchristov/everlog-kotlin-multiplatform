package com.everlog.android.auth.data

import com.everlog.android.auth.data.model.UserDto
import com.everlog.android.common.analytics.Analytics
import com.everlog.android.common.logging.ErrorReports
import com.everlog.android.common.persistence.PreferencesManager
import com.google.gson.Gson
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding

// Keeps the user in memory once read, so the app holds one instance. Analytics and error reports are credited to
// whoever signs in.
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class, binding = binding<UserSession>())
@Inject
class RealUserSession(
    private val analytics: Analytics,
    private val errorReports: ErrorReports,
) : PreferencesManager(), UserSession {

    private enum class PreferenceKeys {
        USER,
    }

    private var userAccountCache: UserDto? = null

    override fun user(): UserDto? {
        if (userAccountCache == null) {
            val json = getPreference(PreferenceKeys.USER.name, "")
            if (!json.isNullOrEmpty()) {
                userAccountCache = Gson().fromJson(json, UserDto::class.java)
            }
        }
        return userAccountCache
    }

    // Called each time the user's document loads, so only a different user is identified again
    override fun updateUser(user: UserDto) {
        val signedIn = user()?.id
        userAccountCache = user
        savePreference(Gson().toJson(user), PreferenceKeys.USER.name)
        if (user.id != signedIn) identify(user.id)
    }

    override fun clearUser() {
        val signedIn = user() != null
        userAccountCache = null
        removePreference(PreferenceKeys.USER.name)
        if (signedIn) identify(null)
    }

    private fun identify(userId: String?) {
        analytics.identify(userId)
        errorReports.identify(userId)
    }
}
