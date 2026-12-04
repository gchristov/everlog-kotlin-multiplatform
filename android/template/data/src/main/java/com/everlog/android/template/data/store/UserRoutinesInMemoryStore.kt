package com.everlog.android.template.data.store

import com.everlog.android.common.data.store.InMemoryCollectionStore
import com.everlog.android.common.data.store.events.ColStoreItemsLoadedEvent
import com.everlog.android.template.data.model.RoutineDto

/**
 * [UserRoutinesStore] for Firebase Test Lab runs, kept in memory.
 */
class UserRoutinesInMemoryStore(private val decorator: RoutineDecorator) : InMemoryCollectionStore<RoutineDto>() {

    companion object {
        const val COLLECTION = "routines"
    }

    override fun getCollection(): String {
        return COLLECTION
    }

    override fun getOrder(): Comparator<RoutineDto> {
        return compareBy(nullsFirst()) { it.name }
    }

    override fun decorateItem(item: RoutineDto) {
        decorator.decorate(item)
    }

    override fun getCollectionStoreItemLoadedEvent(items: List<RoutineDto>?,
                                                   error: Throwable?,
                                                   fromCache: Boolean): ColStoreItemsLoadedEvent<RoutineDto> {
        return ColStoreRoutinesLoadedEvent(items, error, fromCache)
    }
}
