package com.everlog.android.reminder.data

import com.everlog.android.reminder.data.model.AppUsageNotification

/**
 * Reminds the user to come back when they haven't been in the app for a while. A single alarm is set for the next
 * reminder when they leave the app, and cancelled when they return. Each reminder that shows sets the alarm for the
 * next one, further out, until [AppUsageNotification.maxReminders].
 */
interface UsageReminders {
    // The user is leaving the app: records that they were active and sets the alarm for the first reminder
    fun schedule(now: Long = System.currentTimeMillis())

    // Sets the alarm again without recording activity, after a reboot or an update, which clear or replace it
    fun reschedule(now: Long = System.currentTimeMillis())

    /**
     * The alarm went off. It can't be trusted to mean a reminder is due: the user may have been active since it was
     * set, and older app versions set alarms that can't be cancelled, which keep firing. So it only shows one if it's
     * due, then sets the alarm for the next one.
     */
    fun onAlarm(now: Long = System.currentTimeMillis())

    // The user is back: the shown reminder and the next alarm go
    fun cancel()
}

// On the reminder's open app intent, so the open can be attributed to it. The names notifications already posted have.
object UsageReminderExtras {
    const val ATTEMPT = "EXTRA_APP_USAGE_REMINDER_ATTEMPT"
    const val TITLE = "EXTRA_APP_USAGE_REMINDER_TITLE"
}

// When the user was last in the app, which the app keeps with its launch counters and binds
interface LastActive {
    fun at(): Long

    fun record(now: Long)
}

// Posts the reminder, which reminder:feature binds
interface ReminderNotifier {
    // False when notifications, or the channel the reminder is posted to, are turned off
    fun canShow(): Boolean

    fun show(reminder: AppUsageNotification.Reminder)

    fun cancel()
}

// The one alarm the next reminder waits on
interface ReminderAlarm {
    fun set(atMillis: Long)

    fun cancel()
}
