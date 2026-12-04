package com.everlog.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.everlog.android.common.kotlin.di.appGraph
import com.everlog.android.reminder.ReminderGraph
import com.everlog.android.reminder.data.RealUsageReminders
import timber.log.Timber

// Alarms installed versions set point at this class by its full name, so it keeps the app's package
class AppUsageReceiver : BroadcastReceiver() {

    // An alarm or a reboot can start the process, so the reminder's schedule from Remote Config may still be loading
    override fun onReceive(context: Context, intent: Intent?) {
        val graph = context.appGraph<ReminderGraph>()
        val pending = goAsync()
        graph.remoteConfig.ready {
            handle(graph, intent)
            pending.finish()
        }
    }

    private fun handle(graph: ReminderGraph, intent: Intent?) {
        when (intent?.action) {
            // A reboot clears the alarm and an update keeps the old one, so set it again
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                Timber.tag(RealUsageReminders.TAG).i("Received %s, rescheduling app usage reminder", intent.action)
                graph.usageReminders.reschedule()
            }
            else -> {
                Timber.tag(RealUsageReminders.TAG).i("Received request to show app usage reminder")
                graph.usageReminders.onAlarm()
            }
        }
    }
}
