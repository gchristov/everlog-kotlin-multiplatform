package com.everlog.android.plan.data.store

import com.everlog.android.auth.data.UserSession
import com.everlog.android.common.data.store.CollectionStore
import com.everlog.android.common.data.store.DocumentStore
import com.everlog.android.common.kotlin.di.TestLab
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.template.data.store.RoutineDecorator
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

// The plan stores, one of each until destroy(). Test Lab runs keep plans in memory, so robots don't create data.
@SingleIn(AppScope::class)
@Inject
class PlanStores(
    private val session: UserSession,
    private val testLab: TestLab,
    private val decorator: RoutineDecorator,
) {
    private var plans: CollectionStore<PlanDto>? = null
    private var plan: DocumentStore<PlanDto>? = null

    @Synchronized
    fun plansStore(): CollectionStore<PlanDto> = plans ?: (
        if (testLab.isRun()) UserPlansInMemoryStore(decorator) else UserPlansStore(session, decorator)
    ).also {
        plans = it
        // The list it holds shows its exercises as they are now, e.g. once they've loaded late
        decorator.onLateArrival { redecorate() }
    }

    @Synchronized
    fun planStore(): DocumentStore<PlanDto> =
        plan ?: (if (testLab.isRun()) UserPlanInMemoryStore(decorator) else UserPlanStore(session, decorator, testLab)).also { plan = it }

    @Synchronized
    fun destroy() {
        plans?.destroy()
        plans = null
        plan?.destroy()
        plan = null
    }

    @Synchronized
    private fun redecorate() {
        plans?.redecorate()
    }
}
