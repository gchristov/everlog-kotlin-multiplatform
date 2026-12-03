package com.everlog.android.workout.details

import com.everlog.android.common.navigation.RatePrompt
import com.everlog.android.workout.data.getDurationMillis
import com.everlog.android.workout.data.model.WorkoutDto
import java.util.concurrent.TimeUnit

/**
 * A finished workout asks for a rating. Short ones don't, as they're likely tests or accidental saves.
 */
object WorkoutRatePrompt {
    private const val SOURCE = "workout_completed"
    private val MinDurationMillis = TimeUnit.MINUTES.toMillis(5)

    @JvmStatic
    fun forFinished(workout: WorkoutDto, delayMillis: Long): RatePrompt? {
        if (workout.getDurationMillis() < MinDurationMillis) return null
        return RatePrompt(source = SOURCE, actionId = "$SOURCE:${workout.uuid}", delayMillis = delayMillis)
    }
}
