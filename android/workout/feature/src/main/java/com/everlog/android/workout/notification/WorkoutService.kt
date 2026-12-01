package com.everlog.android.workout.notification

import com.everlog.android.workout.WorkoutGraph
import com.everlog.android.common.kotlin.di.appGraph
import android.app.Notification
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.everlog.android.common.data.model.workout.WorkoutDto
import com.everlog.android.common.data.model.workout.WorkoutState
import com.everlog.android.common.kotlin.notification.AppNotifications
import com.everlog.android.workout.data.getNextIncompleteState
import com.everlog.android.workout.data.notification.ShownSet
import com.everlog.android.workout.data.notification.WorkoutBroadcasts
import com.everlog.android.workout.R
import com.everlog.android.workout.WorkoutExtras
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

    private var mWorkout: WorkoutDto? = null
    // What the workout screen has selected, if it says
    private var mShown: ShownSet? = null

    // The set the notification shows, which its buttons act on
    private var mNextState: WorkoutState? = null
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

        fun start(context: Context, workout: WorkoutDto, shown: ShownSet?) {
            context.startService(
                Intent(context, WorkoutService::class.java)
                    .setAction(ACTION_SERVICE_START)
                    .putExtra(WorkoutExtras.WORKOUT, workout)
                    .putExtra(WorkoutBroadcasts.EXTRA_SHOWN_SET, shown),
            )
        }

        fun stop(context: Context) {
            context.startService(Intent(context, WorkoutService::class.java).setAction(ACTION_SERVICE_STOP))
        }

        fun update(context: Context, workout: WorkoutDto, shown: ShownSet?) {
            LocalBroadcastManager.getInstance(context).sendBroadcast(
                Intent(WorkoutBroadcasts.SERVICE_SET_UPDATED)
                    .putExtra(WorkoutExtras.WORKOUT, workout)
                    .putExtra(WorkoutBroadcasts.EXTRA_SHOWN_SET, shown),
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
    private val analytics by lazy { graph.workoutServiceAnalytics }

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
        analytics.weightModified()
        val intent = Intent(if (increase) WorkoutBroadcasts.REQUEST_INCREASE_WEIGHT else WorkoutBroadcasts.REQUEST_DECREASE_WEIGHT)
        intent.putExtra(WorkoutBroadcasts.EXTRA_WORKOUT_STATE, mNextState)
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    private fun handleRepsChange(increase: Boolean) {
        analytics.repsModified()
        val intent = Intent(if (increase) WorkoutBroadcasts.REQUEST_INCREASE_REPS else WorkoutBroadcasts.REQUEST_DECREASE_REPS)
        intent.putExtra(WorkoutBroadcasts.EXTRA_WORKOUT_STATE, mNextState)
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    // Only the new workout screen shows these, and logs them itself
    private fun handleTimeChange(increase: Boolean) {
        val intent = Intent(if (increase) WorkoutBroadcasts.REQUEST_INCREASE_TIME else WorkoutBroadcasts.REQUEST_DECREASE_TIME)
        intent.putExtra(WorkoutBroadcasts.EXTRA_WORKOUT_STATE, mNextState)
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    private fun handleStopExerciseTimer() {
        analytics.timerStoppedExercise()
        val intent = Intent(WorkoutBroadcasts.REQUEST_TIMER_EXERCISE_STOP)
        intent.putExtra(WorkoutBroadcasts.EXTRA_WORKOUT_STATE, mNextState)
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    // The main button, which starts a timed set's timer first, like the workout screen's
    private fun handleComplete() {
        if (mShown?.startsTimer == true) {
            analytics.timerStartedExercise()
        } else {
            analytics.nextExercise()
        }
        val intent = Intent(WorkoutBroadcasts.REQUEST_COMPLETE_SET)
        intent.putExtra(WorkoutBroadcasts.EXTRA_WORKOUT_STATE, mNextState)
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    private fun handleStopRestTimer() {
        analytics.timerStoppedRest()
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
        val state = WorkoutNotificationState.from(mWorkout, mRestTimer, mShown)
        return WorkoutNotificationBuilder(this, graph.userSettings.weightUnit()).build(notificationChannelId(), state, mWorkout)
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
            // Rest timer updates don't carry the workout, so keep the last one we were sent.
            mRestTimer = WorkoutNotificationState.RestTimer(
                    remainingSeconds = intent.getIntExtra(WorkoutBroadcasts.EXTRA_REST_TIMER_REMAINING_SECONDS, 0),
                    remainingPercent = intent.getIntExtra(WorkoutBroadcasts.EXTRA_REST_TIMER_PROGRESS, 100))
        } else {
            mRestTimer = null
            mWorkout = intent?.getSerializableExtra(WorkoutExtras.WORKOUT) as? WorkoutDto
            // The old workout screen doesn't say which set to show
            mShown = intent?.getSerializableExtra(WorkoutBroadcasts.EXTRA_SHOWN_SET) as? ShownSet
            mNextState = mShown?.position ?: mWorkout?.getNextIncompleteState()
        }
    }
}
