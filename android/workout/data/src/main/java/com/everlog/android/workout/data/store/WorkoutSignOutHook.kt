package com.everlog.android.workout.data.store

import com.everlog.android.auth.data.SignOutHook
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

// The workout stores stop listening
@ContributesIntoSet(AppScope::class)
@Inject
class WorkoutSignOutHook(private val stores: WorkoutStores) : SignOutHook {
    override fun onSignedOut() {
        stores.destroy()
    }
}
