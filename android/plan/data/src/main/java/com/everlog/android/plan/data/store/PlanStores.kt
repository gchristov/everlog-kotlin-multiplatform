package com.everlog.android.plan.data.store

import com.everlog.android.common.kotlin.AppContext
import com.everlog.android.common.kotlin.di.appGraph
import com.everlog.android.common.kotlin.di.CommonGraph
import com.everlog.android.auth.data.UserSession
import com.everlog.android.common.data.store.CollectionStore
import com.everlog.android.common.data.store.DocumentStore
import com.everlog.android.plan.data.model.PlanDto

// The plan stores, one of each until destroy(). Test Lab runs keep plans in memory, so robots don't create data.
object PlanStores {

    // Set by the app at startup, until the app's graph builds the stores
    lateinit var session: UserSession

    private var plans: CollectionStore<PlanDto>? = null
    private var plan: DocumentStore<PlanDto>? = null

    @JvmStatic
    @Synchronized
    fun plansStore(): CollectionStore<PlanDto> =
        plans ?: (if (inMemory()) UserPlansInMemoryStore() else UserPlansStore(session)).also { plans = it }

    @JvmStatic
    @Synchronized
    fun planStore(): DocumentStore<PlanDto> =
        plan ?: (if (inMemory()) UserPlanInMemoryStore() else UserPlanStore(session)).also { plan = it }

    // The list it holds shows its exercises as they are now, e.g. once they've loaded late
    @Synchronized
    fun redecorate() {
        plans?.redecorate()
    }

    @JvmStatic
    @Synchronized
    fun destroy() {
        plans?.destroy()
        plans = null
        plan?.destroy()
        plan = null
    }

    private fun inMemory() = AppContext.appGraph<CommonGraph>().testLab.isRun()
}
