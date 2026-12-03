package com.everlog.android.settings.data

import com.everlog.android.auth.data.ProLostHook
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

// A muscle goal only Pro allows goes back to the user's history
@ContributesIntoSet(AppScope::class)
@Inject
class SettingsProLostHook(private val settings: UserSettings) : ProLostHook {
    override fun onProLost() {
        if (settings.muscleGoal().proLocked()) {
            settings.setMuscleGoal(MuscleGoal.HISTORY)
        }
    }
}
