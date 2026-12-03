package com.everlog.android.auth.data

import com.everlog.android.auth.data.model.UserDto
import com.everlog.android.common.test.FakeAnalytics
import com.everlog.android.common.test.FakeErrorReports
import com.everlog.android.common.test.InMemorySharedPreferences
import com.everlog.android.common.test.install
import com.everlog.android.common.test.uninstall
import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

class RealUserSessionTest {

    private val user = UserDto(id = "user", displayName = "Sam Lee")
    private val analytics = FakeAnalytics()
    private val errorReports = FakeErrorReports()

    @Before
    fun setUp() {
        InMemorySharedPreferences.install()
    }

    @After
    fun tearDown() {
        InMemorySharedPreferences.uninstall()
    }

    @Test
    fun `has no user until one signs in`() {
        val session = RealUserSession(analytics, errorReports)

        assertThat(session.user()).isNull()
        assertThrows(IllegalStateException::class.java) { session.requireUserId() }
    }

    @Test
    fun `keeps the signed-in user for the next launch`() {
        RealUserSession(analytics, errorReports).updateUser(user)

        val next = RealUserSession(analytics, errorReports)

        assertThat(next.user()).isEqualTo(user)
        assertThat(next.requireUserId()).isEqualTo("user")
    }

    @Test
    fun `forgets the user when cleared`() {
        val session = RealUserSession(analytics, errorReports)
        session.updateUser(user)

        session.clearUser()

        assertThat(session.user()).isNull()
        assertThat(RealUserSession(analytics, errorReports).user()).isNull()
    }

    @Test
    fun `credits analytics to the user who signs in, once`() {
        val session = RealUserSession(analytics, errorReports)

        session.updateUser(user)
        session.updateUser(user.copy(displayName = "Sam"))

        assertThat(analytics.userIds).containsExactly("user")
    }

    @Test
    fun `credits analytics to a different user signing in`() {
        val session = RealUserSession(analytics, errorReports)
        session.updateUser(user)

        session.updateUser(UserDto(id = "other"))

        assertThat(analytics.userIds).containsExactly("user", "other").inOrder()
        assertThat(errorReports.userIds).containsExactly("user", "other").inOrder()
    }

    @Test
    fun `stops crediting analytics to the user who signs out`() {
        val session = RealUserSession(analytics, errorReports)
        session.updateUser(user)

        session.clearUser()
        session.clearUser()

        assertThat(analytics.userIds).containsExactly("user", null).inOrder()
        assertThat(errorReports.userIds).containsExactly("user", null).inOrder()
    }
}
