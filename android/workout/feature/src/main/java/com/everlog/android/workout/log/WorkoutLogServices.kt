package com.everlog.android.workout.log

import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.settings.data.MuscleGoal
import com.everlog.android.settings.data.UserSettings
import com.everlog.android.workout.notification.WorkoutNotificationState

/**
 * Read again each time the screen shows, as they can change in Settings meanwhile.
 */
internal interface WorkoutLogSettings {
    fun weightUnit(): WeightUnit

    // In the user's unit
    fun weightIncrease(): Float

    fun keepScreenOn(): Boolean

    // What fills sets in: off, last time or a 1RM goal
    fun muscleGoal(): MuscleGoal
}

internal class RealWorkoutLogSettings(private val settings: UserSettings) : WorkoutLogSettings {
    override fun weightUnit(): WeightUnit = settings.weightUnit()

    override fun weightIncrease(): Float = settings.weightIncrease()

    override fun keepScreenOn(): Boolean = settings.keepScreenOn()

    override fun muscleGoal(): MuscleGoal = settings.muscleGoal()
}

/**
 * WorkoutService's notification, while the screen is open. It's sent what to show after every change and a rest's
 * countdown every second; its buttons come back as broadcasts (WorkoutLogNotificationReceiver).
 */
interface WorkoutLogNotification {
    fun start(shown: WorkoutNotificationState)

    fun stop()

    fun update(shown: WorkoutNotificationState)

    fun showRest(remainingPercent: Int, remainingSeconds: Int)
}

/**
 * The sound and vibration when a countdown runs out. Called from the view-model rather than the screen, so they
 * play with the phone locked.
 */
interface WorkoutLogAlerts {
    fun timerRanOut()
}

// How the user opened or closed the keypad, by the id analytics logs. Opening and closing as sets are completed or the
// workout is edited isn't logged.
enum class KeypadShownFrom(val id: String) {
    Cell("cell"),
    Button("button"),
}

enum class KeypadHiddenBy(val id: String) {
    Collapse("collapse"),
    Back("back"),
}
