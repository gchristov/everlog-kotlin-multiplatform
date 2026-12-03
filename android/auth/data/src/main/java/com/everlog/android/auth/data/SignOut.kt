package com.everlog.android.auth.data

import com.everlog.android.common.analytics.Analytics
import dev.zacsweers.metro.Inject

// What signing out clears on the phone: every module's hooks, then the signed-in user
@Inject
class SignOut(
    private val analytics: Analytics,
    private val session: UserSession,
    private val hooks: Set<SignOutHook>,
) {
    fun clearSignedInState() {
        // Before the user is cleared, which stops analytics crediting events to them
        analytics.log("user_logout")
        hooks.forEach { it.onSignedOut() }
        session.clearUser()
    }
}
