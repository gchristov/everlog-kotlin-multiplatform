package com.everlog.android.workout.notification

import android.app.Notification
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.everlog.android.common.kotlin.di.appGraph
import com.everlog.android.common.kotlin.notification.AppNotifications
import com.everlog.android.workout.R
import com.everlog.android.workout.WorkoutGraph
import com.everlog.android.workout.data.notification.WorkoutBroadcasts
import timber.log.Timber

/**
 * Shows the ongoing workout's notification while its workout screen is open.
 *
 * The workout screen starts the service when it opens and stops it when it closes for good: the workout is
 * finished or discarded, or the screen goes away, e.g. swiped away from recents. Being rebuilt, e.g. for a dark
 * mode change, doesn't count. The notification's buttons are handled by the screen, so the service never runs
 * without it. Opening the app again offers to resume the workout.
 */
class WorkoutService : Service() {

    // State

    // Whether the workout screen has started the service and not stopped it since
    private var mStarted = false

    // What the workout screen last sent: the set to do next, which the buttons act on, done or no exercises
    private var mShown: WorkoutNotificationState? = null
    private var mRestTimer: WorkoutNotificationState.RestTimer? = null

    private var mReceiver: BroadcastReceiver? = null

    companion object {
        private const val TAG = "WorkoutService"
        // One workout at a time, so one fixed id: each start replaces the same notification
        private const val NOTIFICATION_ID = 0x1611

        internal const val ACTION_OPEN_WORKOUT = "ACTION_OPEN_WORKOUT"
        internal const val ACTION_DECREASE_WEIGHT = "ACTION_DECREASE_WEIGHT"
        internal const val ACTION_INCREASE_WEIGHT = "ACTION_INCREASE_WEIGHT"
        internal const val ACTION_DECREASE_REPS = "ACTION_DECREASE_REPS"
        internal const val ACTION_INCREASE_REPS = "ACTION_INCREASE_REPS"
        internal const val ACTION_DECREASE_TIME = "ACTION_DECREASE_TIME"
        internal const val ACTION_INCREASE_TIME = "ACTION_INCREASE_TIME"
        internal const val ACTION_TIMER_EXERCISE_STOP = "ACTION_TIMER_EXERCISE_STOP"
        internal const val ACTION_TIMER_REST_STOP = "ACTION_TIMER_REST_STOP"
        internal const val ACTION_NEXT = "ACTION_NEXT"

        private const val ACTION_SERVICE_START = "ACTION_SERVICE_START"
        private const val ACTION_SERVICE_STOP = "ACTION_SERVICE_STOP"

        fun start(context: Context, shown: WorkoutNotificationState) {
            context.startService(
                Intent(context, WorkoutService::class.java)
                    .setAction(ACTION_SERVICE_START)
                    .putExtra(WorkoutBroadcasts.EXTRA_NOTIFICATION, shown),
            )
        }

        fun stop(context: Context) {
            context.startService(Intent(context, WorkoutService::class.java).setAction(ACTION_SERVICE_STOP))
        }

        fun update(context: Context, shown: WorkoutNotificationState) {
            LocalBroadcastManager.getInstance(context).sendBroadcast(
                Intent(WorkoutBroadcasts.SERVICE_SET_UPDATED).putExtra(WorkoutBroadcasts.EXTRA_NOTIFICATION, shown),
            )
        }

        fun showRest(context: Context, remainingPercent: Int, remainingSeconds: Int) {
            LocalBroadcastManager.getInstance(context).sendBroadcast(
                Intent(WorkoutBroadcasts.SERVICE_SHOW_REST_TIMER)
                    .putExtra(WorkoutBroadcasts.EXTRA_REST_TIMER_PROGRESS, remainingPercent)
                    .putExtra(WorkoutBroadcasts.EXTRA_REST_TIMER_REMAINING_SECONDS, remainingSeconds),
            )
        }
    }

    private val graph by lazy { appGraph<WorkoutGraph>() }
    private val analytics by lazy { graph.analytics }

    override fun onCreate() {
        super.onCreate()
        Timber.tag(TAG).i("Service started")
        setupBroadcastReceivers()
    }

    override fun onDestroy() {
        mReceiver?.let { LocalBroadcastManager.getInstance(this).unregisterReceiver(it) }
        Timber.tag(TAG).i("Service destroyed")
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!mStarted && intent?.action != ACTION_SERVICE_START) {
            // No workout screen to run for, e.g. Android restarting the service (no intent) after the app's
            // process was killed mid-workout, which leaves the notification showing, or a tap on one of that
            // notification's buttons. Stopping removes the notification.
            Timber.tag(TAG).i("Stopping, not started for a workout: action=%s", intent?.action)
            handleStopService(startId)
            return START_STICKY
        }
        when {
            intent?.action.equals(ACTION_SERVICE_START) -> handleStartService(intent)
            intent?.action.equals(ACTION_SERVICE_STOP) -> handleStopService(startId)
            intent?.action.equals(ACTION_DECREASE_WEIGHT) -> handleWeightChange(false)
            intent?.action.equals(ACTION_INCREASE_WEIGHT) -> handleWeightChange(true)
            intent?.action.equals(ACTION_DECREASE_REPS) -> handleRepsChange(false)
            intent?.action.equals(ACTION_INCREASE_REPS) -> handleRepsChange(true)
            intent?.action.equals(ACTION_DECREASE_TIME) -> handleTimeChange(false)
            intent?.action.equals(ACTION_INCREASE_TIME) -> handleTimeChange(true)
            intent?.action.equals(ACTION_TIMER_REST_STOP) -> handleStopRestTimer()
            intent?.action.equals(ACTION_TIMER_EXERCISE_STOP) -> handleStopExerciseTimer()
            intent?.action.equals(ACTION_NEXT) -> handleComplete()
        }
        return START_STICKY
    }

    // Handlers

    private fun handleStartService(intent: Intent?) {
        mStarted = true
        setupWorkoutState(intent)
        AppNotifications.startForeground(this,
                NOTIFICATION_ID,
                buildNotification(),
                notificationChannelOptions())
    }

    private fun handleStopService(startId: Int) {
        mStarted = false
        stopForeground(true)
        // Only stops if no start came in after this stop, otherwise the service would be destroyed with
        // the newer start's notification still showing
        stopSelf(startId)
    }

    private fun handleSetUpdated(intent: Intent?) {
        setupWorkoutState(intent)
        refreshNotification()
    }

    private fun handleShowRestTimer(intent: Intent?) {
        setupWorkoutState(intent)
        refreshNotification()
    }

    private fun handleWeightChange(increase: Boolean) {
        analytics.log("workout_service_weight_modified")
        val intent = Intent(if (increase) WorkoutBroadcasts.REQUEST_INCREASE_WEIGHT else WorkoutBroadcasts.REQUEST_DECREASE_WEIGHT)
        intent.putExtra(WorkoutBroadcasts.EXTRA_SET, (mShown as? WorkoutNotificationState.NextSet)?.ref)
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    private fun handleRepsChange(increase: Boolean) {
        analytics.log("workout_service_reps_modified")
        val intent = Intent(if (increase) WorkoutBroadcasts.REQUEST_INCREASE_REPS else WorkoutBroadcasts.REQUEST_DECREASE_REPS)
        intent.putExtra(WorkoutBroadcasts.EXTRA_SET, (mShown as? WorkoutNotificationState.NextSet)?.ref)
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    // Only the new workout screen shows these, and logs them itself
    private fun handleTimeChange(increase: Boolean) {
        val intent = Intent(if (increase) WorkoutBroadcasts.REQUEST_INCREASE_TIME else WorkoutBroadcasts.REQUEST_DECREASE_TIME)
        intent.putExtra(WorkoutBroadcasts.EXTRA_SET, (mShown as? WorkoutNotificationState.NextSet)?.ref)
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    private fun handleStopExerciseTimer() {
        analytics.log("workout_service_timer_stopped_exercise")
        val intent = Intent(WorkoutBroadcasts.REQUEST_TIMER_EXERCISE_STOP)
        intent.putExtra(WorkoutBroadcasts.EXTRA_SET, (mShown as? WorkoutNotificationState.NextSet)?.ref)
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    // The main button, which starts a timed set's timer first, like the workout screen's
    private fun handleComplete() {
        if ((mShown as? WorkoutNotificationState.NextSet)?.startsTimer == true) {
            analytics.log("workout_service_timer_started_exercise")
        } else {
            analytics.log("workout_service_next_exercise")
        }
        val intent = Intent(WorkoutBroadcasts.REQUEST_COMPLETE_SET)
        intent.putExtra(WorkoutBroadcasts.EXTRA_SET, (mShown as? WorkoutNotificationState.NextSet)?.ref)
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    private fun handleStopRestTimer() {
        analytics.log("workout_service_timer_stopped_rest")
        LocalBroadcastManager.getInstance(this).sendBroadcast(Intent(WorkoutBroadcasts.REQUEST_TIMER_REST_STOP))
    }

    private fun refreshNotification() {
        if (!mStarted) {
            // Stopped, an update arriving late would post a notification nothing removes
            return
        }
        AppNotifications.notify(NOTIFICATION_ID,
                buildNotification(),
                notificationChannelOptions())
    }

    private fun buildNotification(): Notification {
        val next = mShown as? WorkoutNotificationState.NextSet
        val state = mRestTimer?.let { WorkoutNotificationState.Rest(it.remainingSeconds, it.remainingPercent, next) }
            ?: mShown
            ?: WorkoutNotificationState.NoExercises
        return WorkoutNotificationBuilder(this, graph.userSettings.weightUnit()).build(notificationChannelId(), state)
    }

    // Notification channel

    private fun notificationChannelId(): String {
        return getString(R.string.notification_channel_workout)
    }

    private fun notificationChannelOptions(): AppNotifications.NotificationChannelOptions {
        return AppNotifications.NotificationChannelOptions(notificationChannelId(),
                "Ongoing Workouts",
                "Keep track of your workout without unlocking your phone.",
                important = true,
                disableSound = true)
    }

    // Setup

    private fun setupBroadcastReceivers() {
        val filter = IntentFilter()
        filter.addAction(WorkoutBroadcasts.SERVICE_SET_UPDATED)
        filter.addAction(WorkoutBroadcasts.SERVICE_SHOW_REST_TIMER)
        mReceiver = object : BroadcastReceiver() {

            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    WorkoutBroadcasts.SERVICE_SET_UPDATED -> handleSetUpdated(intent)
                    WorkoutBroadcasts.SERVICE_SHOW_REST_TIMER -> handleShowRestTimer(intent)
                }
            }
        }
        LocalBroadcastManager.getInstance(this).registerReceiver(mReceiver!!, filter)
    }

    private fun setupWorkoutState(intent: Intent?) {
        if (intent?.hasExtra(WorkoutBroadcasts.EXTRA_REST_TIMER_PROGRESS) == true) {
            // Rest timer updates don't carry the set, so keep the last one we were sent
            mRestTimer = WorkoutNotificationState.RestTimer(
                    remainingSeconds = intent.getIntExtra(WorkoutBroadcasts.EXTRA_REST_TIMER_REMAINING_SECONDS, 0),
                    remainingPercent = intent.getIntExtra(WorkoutBroadcasts.EXTRA_REST_TIMER_PROGRESS, 100))
        } else {
            mRestTimer = null
            @Suppress("DEPRECATION")
            mShown = intent?.getSerializableExtra(WorkoutBroadcasts.EXTRA_NOTIFICATION) as? WorkoutNotificationState
        }
    }
}
