package com.everlog.android.workout.data

import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.AppScope
import com.everlog.android.common.persistence.PreferencesManager
import com.everlog.android.workout.data.model.WorkoutDto
import com.everlog.android.workout.data.model.ongoing.OngoingWorkoutJson
import com.google.gson.Gson

@SingleIn(AppScope::class)
@Inject
class WorkoutManager : PreferencesManager() {

    private enum class PreferenceKeys {
        ONGOING_WORKOUT
    }

    companion object {

        private const val TAG = "WorkoutManager"

    }

    fun hasOngoingWorkout(): Boolean {
        return ongoingWorkout() != null
    }

    fun clearOngoingWorkout() {
        val editor = preferences.edit()
        editor.remove(PreferenceKeys.ONGOING_WORKOUT.name)
        editor.apply()
    }

    fun ongoingWorkout(): WorkoutDto? {
        val json = getPreference(PreferenceKeys.ONGOING_WORKOUT.name, "")
        if (!json.isNullOrEmpty()) {
            return Gson().fromJson(json, WorkoutDto::class.java)
        }
        return null
    }

    /**
     * @return true if the given workout is the saved ongoing one, e.g. when it's being resumed
     */
    fun isOngoingWorkout(workout: WorkoutDto): Boolean {
        return savedCopyOf(workout) != null
    }

    /**
     * @return the saved copy of the given workout if it's the ongoing one, with everything done since it started
     */
    fun savedCopyOf(workout: WorkoutDto): WorkoutDto? {
        return ongoingWorkout()?.takeIf { workout.uuid != null && it.uuid == workout.uuid }
    }

    fun setOngoingWorkout(workout: WorkoutDto) {
        savePreference(Gson().toJson(workout), PreferenceKeys.ONGOING_WORKOUT.name)
    }

    // The same saved workout as the workout screen keeps it, with its removed sets and suggestions
    fun ongoingSnapshot(): OngoingWorkoutJson? {
        val json = getPreference(PreferenceKeys.ONGOING_WORKOUT.name, "")
        return if (json.isNullOrEmpty()) null else Gson().fromJson(json, OngoingWorkoutJson::class.java)
    }

    fun setOngoingSnapshot(snapshot: OngoingWorkoutJson) {
        savePreference(Gson().toJson(snapshot), PreferenceKeys.ONGOING_WORKOUT.name)
    }
}