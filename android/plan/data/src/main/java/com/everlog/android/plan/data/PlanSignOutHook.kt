package com.everlog.android.plan.data

import com.everlog.android.auth.data.SignOutHook
import com.everlog.android.plan.data.store.PlanStores
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

// The plan stores stop listening, and the ongoing plan goes
@ContributesIntoSet(AppScope::class)
@Inject
class PlanSignOutHook(
    private val progress: PlanProgress,
    private val stores: PlanStores,
) : SignOutHook {
    override fun onSignedOut() {
        stores.destroy()
        progress.clearOngoingPlan()
    }
}
