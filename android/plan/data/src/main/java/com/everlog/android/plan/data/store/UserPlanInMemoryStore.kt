package com.everlog.android.plan.data.store

import com.everlog.android.template.data.store.RoutineDecorator
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.common.data.store.InMemoryDocumentStore
import com.everlog.android.common.data.store.events.DocStoreItemLoadedEvent

/**
 * [UserPlanStore] for Firebase Test Lab runs, kept in memory.
 */
class UserPlanInMemoryStore(private val decorator: RoutineDecorator) : InMemoryDocumentStore<PlanDto>() {

    override fun getType(): Class<PlanDto> {
        return PlanDto::class.java
    }

    override fun getCollection(): String {
        return UserPlansInMemoryStore.COLLECTION
    }

    override fun decorateItem(item: PlanDto) {
        PlanInMemoryDecorator(decorator).decoratePlan(item)
    }

    override fun getDocumentStoreItemLoadedEvent(item: PlanDto?,
                                                 hasPendingWrites: Boolean,
                                                 fromCache: Boolean,
                                                 error: Throwable?): DocStoreItemLoadedEvent<PlanDto?> {
        return DocStorePlanLoadedEvent(item, hasPendingWrites, fromCache, error)
    }
}
