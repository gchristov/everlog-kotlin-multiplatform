package com.everlog.android.plan.data.store

import com.everlog.android.template.data.store.RoutineDecorator
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.common.data.store.InMemoryCollectionStore
import com.everlog.android.common.data.store.events.ColStoreItemsLoadedEvent

/**
 * [UserPlansStore] for Firebase Test Lab runs, kept in memory.
 */
class UserPlansInMemoryStore(private val decorator: RoutineDecorator) : InMemoryCollectionStore<PlanDto>() {

    companion object {
        const val COLLECTION = "plans"
    }

    override fun getCollection(): String {
        return COLLECTION
    }

    override fun getOrder(): Comparator<PlanDto> {
        return compareBy(nullsFirst()) { it.name }
    }

    override fun decorateItem(item: PlanDto) {
        PlanInMemoryDecorator(decorator).decoratePlan(item)
    }

    override fun getCollectionStoreItemLoadedEvent(items: List<PlanDto>?,
                                                   error: Throwable?,
                                                   fromCache: Boolean): ColStoreItemsLoadedEvent<PlanDto> {
        return ColStorePlansLoadedEvent(items, error, fromCache)
    }
}
