package com.everlog.android.reminder.data

import com.everlog.android.auth.data.LoginState
import com.everlog.android.common.analytics.Analytics
import com.everlog.android.common.remoteconfig.RemoteConfig
import com.everlog.android.common.remoteconfig.json
import com.everlog.android.reminder.data.model.AppUsageNotification
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import timber.log.Timber
import java.util.Date

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class RealUsageReminders(
    private val state: ReminderState,
    private val launches: AppLaunches,
    private val loginState: LoginState,
    private val remoteConfig: RemoteConfig,
    private val alarm: ReminderAlarm,
    private val notifier: ReminderNotifier,
    private val analytics: Analytics,
) : UsageReminders {

    companion object {
        // The tag the reminder's logs have always had
        const val TAG = "AppUsageReminderManager"
    }

    override fun schedule(now: Long) {
        launches.recordActivity(now)
        scheduleNext(now)
    }

    override fun reschedule(now: Long) = scheduleNext(now)

    override fun onAlarm(now: Long) {
        val reminder = nextReminder(now)
        if (reminder?.isDue(now) == true && !notifier.canShow()) {
            // Don't count a reminder the user can't see. Leaving the app sets the alarm again.
            Timber.tag(TAG).i("Skipped app usage reminder - notifications disabled")
            alarm.cancel()
            return
        }
        if (reminder?.isDue(now) == true) {
            notifier.show(reminder)
            state.setShown(now, reminder.attempt)
            analytics.log("app_usage_reminder_shown", "attempt" to reminder.attempt, "title" to reminder.title)
            Timber.tag(TAG).i("Showed app usage reminder: attempt=%s", reminder.attempt)
        } else {
            Timber.tag(TAG).i("Skipped app usage reminder: due=%s", reminder?.let { Date(it.dueAtMillis) })
        }
        scheduleNext(now)
    }

    override fun cancel() {
        notifier.cancel()
        alarm.cancel()
        Timber.tag(TAG).i("Cancelled app usage reminder")
    }

    private fun scheduleNext(now: Long) {
        alarm.cancel()
        val schedule = schedule() ?: return
        val reminder = nextReminder(now) ?: return
        val alarmAt = reminder.alarmAtMillis(now, schedule.scheduleHourOfDay)
        alarm.set(alarmAt)
        Timber.tag(TAG).i("Scheduled app usage reminder: attempt=%s trigger=%s", reminder.attempt, Date(alarmAt))
    }

    private fun nextReminder(now: Long): AppUsageNotification.Reminder? {
        if (!loginState.loggedIn()) {
            Timber.tag(TAG).i("No app usage reminder - logged out")
            return null
        }
        val schedule = schedule()
        if (schedule == null) {
            Timber.tag(TAG).i("No app usage reminder - schedule invalid")
            return null
        }
        val reminder = schedule.nextReminder(
            // Versions before the tracking started only moved the last launch date on when the home screen was
            // created, not when the user came back to it, so it can be days old for someone who uses the app daily.
            // Don't trust it before the tracking started.
            lastActiveAt = maxOf(launches.lastActiveAt(), state.trackedSince(now)),
            lastShownAt = state.lastShownAt(),
            shownCount = state.shownCount(),
            now = now,
        )
        if (reminder == null) {
            Timber.tag(TAG).i("No app usage reminder - none left until the user is back")
        }
        return reminder
    }

    private fun schedule(): AppUsageNotification? =
        remoteConfig.json<AppUsageNotification>("notification_app_usage")?.takeIf { it.isValid() }
}
