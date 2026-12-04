package com.everlog.android.template.data.store

import com.everlog.android.common.data.store.InMemoryDocumentStore
import com.everlog.android.common.data.store.events.DocStoreItemLoadedEvent
import com.everlog.android.template.data.model.RoutineDto

/**
 * [UserRoutineStore] for Firebase Test Lab runs, kept in memory.
 */
class UserRoutineInMemoryStore(private val decorator: RoutineDecorator) : InMemoryDocumentStore<RoutineDto>() {

    override fun getType(): Class<RoutineDto> {
        return RoutineDto::class.java
    }

    override fun getCollection(): String {
        return UserRoutinesInMemoryStore.COLLECTION
    }

    override fun decorateItem(item: RoutineDto) {
        decorator.decorate(item)
    }

    override fun getDocumentStoreItemLoadedEvent(item: RoutineDto?,
                                                 hasPendingWrites: Boolean,
                                                 fromCache: Boolean,
                                                 error: Throwable?): DocStoreItemLoadedEvent<RoutineDto?> {
        return DocStoreRoutineLoadedEvent(item, hasPendingWrites, fromCache, error)
    }
}
