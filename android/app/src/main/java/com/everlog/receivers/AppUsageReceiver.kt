package com.everlog.receivers

import com.everlog.application.EverlogApplication
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.everlog.managers.AppUsageReminderManager
import timber.log.Timber

class AppUsageReceiver : BroadcastReceiver() {

    // An alarm or a reboot can start the process, so the reminder's schedule from Remote Config may still be loading
    override fun onReceive(context: Context?, intent: Intent?) {
        val pending = goAsync()
        EverlogApplication.graph.remoteConfig.ready {
            handle(intent)
            pending.finish()
        }
    }

    private fun handle(intent: Intent?) {
        when (intent?.action) {
            // A reboot clears the alarm and an update keeps the old one, so set it again
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                Timber.tag(AppUsageReminderManager.TAG).i("Received %s, rescheduling app usage reminder", intent.action)
                AppUsageReminderManager.reschedule()
            }
            else -> {
                Timber.tag(AppUsageReminderManager.TAG).i("Received request to show app usage reminder")
                AppUsageReminderManager.onAlarm()
            }
        }
    }
}
