package com.everlog.android.reminder.data

import com.everlog.android.auth.testfixtures.FakeUserSession
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ReminderVisibilityHookTest {

    private val calls = mutableListOf<String>()
    private val reminders = object : UsageReminders {
        override fun schedule(now: Long) {
            calls += "schedule"
        }

        override fun reschedule(now: Long) {
            calls += "reschedule"
        }

        override fun onAlarm(now: Long) {
            calls += "alarm"
        }

        override fun cancel() {
            calls += "cancel"
        }
    }

    @Test
    fun `coming to the front cancels the reminder`() {
        ReminderVisibilityHook(reminders, FakeUserSession()).onForeground()

        assertThat(calls).containsExactly("cancel")
    }

    @Test
    fun `going to the back schedules the reminder`() {
        ReminderVisibilityHook(reminders, FakeUserSession()).onBackground()

        assertThat(calls).containsExactly("schedule")
    }

    @Test
    fun `no reminder without a signed-in user`() {
        ReminderVisibilityHook(reminders, FakeUserSession(signedIn = null)).onBackground()

        assertThat(calls).isEmpty()
    }
}
