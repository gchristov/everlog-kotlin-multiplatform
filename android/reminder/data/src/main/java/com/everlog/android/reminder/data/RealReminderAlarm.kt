package com.everlog.android.reminder.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import java.util.concurrent.TimeUnit

@ContributesBinding(AppScope::class)
@Inject
class RealReminderAlarm(private val context: Context) : ReminderAlarm {

    private companion object {
        // Alarms installed versions set point at the receiver by this name, so it never changes. It lives in
        // reminder:feature, which this module can't see.
        const val RECEIVER = "com.everlog.receivers.AppUsageReceiver"

        // Must stay fixed so cancel() and setting the alarm again match the pending one
        const val REQUEST_CODE = 0x1610

        // Plain set() lets Android deliver up to 75% of the time until the alarm late, days for a weekly reminder. A
        // window keeps it close to the configured hour without needing the exact alarm permission.
        val WINDOW_MILLIS = TimeUnit.HOURS.toMillis(1)
    }

    private val alarmManager: AlarmManager
        get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun set(atMillis: Long) = alarmManager.setWindow(AlarmManager.RTC_WAKEUP, atMillis, WINDOW_MILLIS, intent())

    override fun cancel() = alarmManager.cancel(intent())

    private fun intent(): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        Intent().setClassName(context, RECEIVER),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}
