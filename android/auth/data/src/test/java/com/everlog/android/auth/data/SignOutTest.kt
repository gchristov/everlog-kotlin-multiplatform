package com.everlog.android.auth.data

import com.everlog.android.auth.data.model.UserDto
import com.everlog.android.common.test.FakeAnalytics
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SignOutTest {

    private val steps = mutableListOf<String>()
    private val analytics = FakeAnalytics()
    private val session = object : UserSession {
        private var signedIn: UserDto? = UserDto(id = "user")

        override fun user() = signedIn

        override fun updateUser(user: UserDto) {
            signedIn = user
        }

        override fun clearUser() {
            steps += "user cleared"
            signedIn = null
        }
    }

    private fun hook(name: String) = object : SignOutHook {
        override fun onSignedOut() {
            steps += "$name cleared, user ${if (session.user() != null) "still there" else "gone"}"
        }
    }

    @Test
    fun `runs every module's hook while the user is still there, then clears the user`() {
        SignOut(analytics, session, setOf(hook("workouts"), hook("settings"))).clearSignedInState()

        assertThat(steps).containsExactly(
            "workouts cleared, user still there",
            "settings cleared, user still there",
            "user cleared",
        ).inOrder()
    }

    @Test
    fun `logs the sign-out before the user is cleared`() {
        val logged = mutableListOf<Boolean>()
        val checking = object : SignOutHook {
            override fun onSignedOut() {
                logged += analytics.logged().contains("user_logout")
            }
        }

        SignOut(analytics, session, setOf(checking)).clearSignedInState()

        assertThat(logged).containsExactly(true)
        assertThat(session.user()).isNull()
    }
}
