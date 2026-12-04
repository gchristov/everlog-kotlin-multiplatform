package com.everlog.android.reminder

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.everlog.android.common.design.R as DesignR
import com.everlog.android.common.kotlin.notification.AppNotifications
import com.everlog.android.common.kotlin.notification.AppNotifications.NotificationChannelOptions
import com.everlog.android.reminder.data.ReminderNotifier
import com.everlog.android.reminder.data.UsageReminderExtras
import com.everlog.android.reminder.data.model.AppUsageNotification
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlin.random.Random

// Posts the reminder on the general channel, as push messages are, opening the app where it starts
@ContributesBinding(AppScope::class)
@Inject
class RealReminderNotifier(private val context: Context) : ReminderNotifier {

    private companion object {
        const val NOTIFICATION_ID = 0x1610
        val CHANNEL = NotificationChannelOptions(
            id = AppNotifications.GENERAL_CHANNEL_ID,
            name = "Notifications",
            description = "Receive updates from Everlog.",
            important = false,
            disableSound = false,
        )
    }

    override fun canShow(): Boolean {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return false
        // The user can also turn off just the channel the reminder is posted to
        val channel = manager.getNotificationChannelCompat(CHANNEL.id)
        return channel == null || channel.importance != NotificationManagerCompat.IMPORTANCE_NONE
    }

    override fun show(reminder: AppUsageNotification.Reminder) =
        AppNotifications.notify(NOTIFICATION_ID, notification(reminder), CHANNEL)

    override fun cancel() = AppNotifications.cancel(NOTIFICATION_ID)

    private fun notification(reminder: AppUsageNotification.Reminder): Notification {
        val builder = NotificationCompat.Builder(context, CHANNEL.id)
            .setContentTitle(reminder.title)
            .setContentText(reminder.description)
            .setStyle(NotificationCompat.BigTextStyle())
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setDefaults(Notification.DEFAULT_ALL)
            .setWhen(System.currentTimeMillis())
            .setSmallIcon(DesignR.drawable.ic_notification)
            .setContentIntent(openApp(reminder))
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            @Suppress("DEPRECATION")
            builder.priority = NotificationCompat.PRIORITY_DEFAULT
        }
        return builder.build()
    }

    // The launcher by its name only, as the app's own notifications open it, rather than as a launcher tap, which
    // brings an open task to the front instead
    private fun openApp(reminder: AppUsageNotification.Reminder): PendingIntent {
        val launcher = context.packageManager.getLaunchIntentForPackage(context.packageName)?.component
        val intent = Intent().setComponent(launcher)
            .putExtra(UsageReminderExtras.ATTEMPT, reminder.attempt)
            .putExtra(UsageReminderExtras.TITLE, reminder.title)
        return PendingIntent.getActivity(context, Random.nextInt(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE)
    }
}
