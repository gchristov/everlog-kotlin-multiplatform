package com.everlog.android.reminder.data

import com.everlog.android.auth.data.LoginState
import com.everlog.android.common.remoteconfig.RemoteConfig
import com.everlog.android.common.test.FakeAnalytics
import com.everlog.android.common.test.InMemorySharedPreferences
import com.everlog.android.common.test.install
import com.everlog.android.common.test.uninstall
import com.everlog.android.reminder.data.model.AppUsageNotification
import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class RealUsageRemindersTest {

    // Every 7 days at 13:00
    private val schedule = """{"title":"Missing your workouts?","description":"Your routine's waiting","scheduleIntervalDays":7,"scheduleHourOfDay":13}"""

    private var remoteSchedule: String? = schedule
    private var notificationsOn = true
    private val alarms = mutableListOf<Long?>()
    private val posted = mutableListOf<AppUsageNotification.Reminder>()
    private var notificationCancelled = false
    private val analytics = FakeAnalytics()
    private val lastActive = object : LastActive {
        var value = 0L

        override fun at() = value

        override fun record(now: Long) {
            value = now
        }
    }
    private lateinit var loginState: LoginState
    private lateinit var defaultTimeZone: TimeZone

    private val remoteConfig = object : RemoteConfig {
        override fun string(key: String) = remoteSchedule.takeIf { key == "notification_app_usage" }

        override fun long(key: String): Long? = null

        override fun refresh() = Unit

        override fun ready(onReady: () -> Unit) = onReady()
    }

    private val alarm = object : ReminderAlarm {
        override fun set(atMillis: Long) {
            alarms += atMillis
        }

        // A cancel shows as null, so a cancel then a set reads as [null, time]
        override fun cancel() {
            alarms += null
        }
    }

    private val notifier = object : ReminderNotifier {
        override fun canShow() = notificationsOn

        override fun show(reminder: AppUsageNotification.Reminder) {
            posted += reminder
        }

        override fun cancel() {
            notificationCancelled = true
        }
    }

    private lateinit var reminders: RealUsageReminders

    @Before
    fun setUp() {
        defaultTimeZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/London"))
        InMemorySharedPreferences.install()
        loginState = LoginState().apply { setLoggedIn(true) }
        reminders = RealUsageReminders(ReminderState(), lastActive, loginState, remoteConfig, alarm, notifier, analytics)
    }

    @After
    fun tearDown() {
        InMemorySharedPreferences.uninstall()
        TimeZone.setDefault(defaultTimeZone)
    }

    private fun at(day: Int, hour: Int) = Calendar.getInstance().apply {
        clear()
        set(2026, Calendar.DECEMBER, day, hour, 0)
    }.timeInMillis

    @Test
    fun `leaving the app records the visit and sets the alarm for a week later at the schedule's hour`() {
        reminders.schedule(now = at(1, 9))

        assertThat(lastActive.value).isEqualTo(at(1, 9))
        assertThat(alarms).containsExactly(null, at(8, 13)).inOrder()
    }

    @Test
    fun `no alarm without a signed-in user`() {
        loginState.setLoggedIn(false)

        reminders.schedule(now = at(1, 9))

        assertThat(alarms).containsExactly(null)
    }

    @Test
    fun `no alarm without a valid schedule`() {
        remoteSchedule = """{"title":"Missing your workouts?"}"""

        reminders.schedule(now = at(1, 9))

        assertThat(alarms).containsExactly(null)
    }

    @Test
    fun `a due alarm shows the reminder, counts it and sets the next one`() {
        reminders.schedule(now = at(1, 9))
        alarms.clear()

        reminders.onAlarm(now = at(8, 13))

        assertThat(posted.single().attempt).isEqualTo(1)
        assertThat(posted.single().title).isEqualTo("Missing your workouts?")
        assertThat(analytics.logged()).containsExactly("app_usage_reminder_shown attempt=1 title=Missing your workouts?")
        assertThat(alarms).containsExactly(null, at(15, 13)).inOrder()
    }

    @Test
    fun `an alarm that isn't due yet shows nothing and sets the alarm again`() {
        reminders.schedule(now = at(1, 9))
        alarms.clear()

        reminders.onAlarm(now = at(5, 13))

        assertThat(posted).isEmpty()
        assertThat(alarms).containsExactly(null, at(8, 13)).inOrder()
    }

    @Test
    fun `a reminder the user can't see isn't counted, and waits for them to leave the app again`() {
        notificationsOn = false
        reminders.schedule(now = at(1, 9))
        alarms.clear()

        reminders.onAlarm(now = at(8, 13))

        assertThat(posted).isEmpty()
        assertThat(analytics.logged()).isEmpty()
        assertThat(alarms).containsExactly(null)
    }

    @Test
    fun `coming back removes the shown reminder and the alarm`() {
        reminders.cancel()

        assertThat(notificationCancelled).isTrue()
        assertThat(alarms).containsExactly(null)
    }

    @Test
    fun `after an update the alarm is set again without counting a visit`() {
        lastActive.value = at(1, 9)

        reminders.reschedule(now = at(3, 20))

        assertThat(lastActive.value).isEqualTo(at(1, 9))
        assertThat(alarms.last()).isNotNull()
    }
}
