package com.everlog.android.template.data.store

import com.everlog.android.auth.data.UserSession
import com.everlog.android.auth.data.requireUserId
import com.everlog.android.common.data.store.FirestoreCollectionStore
import com.everlog.android.common.data.store.events.ColStoreItemAddedEvent
import com.everlog.android.common.data.store.events.ColStoreItemModifiedEvent
import com.everlog.android.common.data.store.events.ColStoreItemRemovedEvent
import com.everlog.android.common.data.store.events.ColStoreItemsLoadedEvent
import com.everlog.android.common.firebase.FirestoreFields
import com.everlog.android.common.firebase.FirestorePaths
import com.everlog.android.template.data.model.RoutineDto
import com.google.firebase.firestore.Query

class UserRoutinesStore(private val session: UserSession, private val decorator: RoutineDecorator) : FirestoreCollectionStore<RoutineDto>() {

    override fun getType(): Class<RoutineDto> {
        return RoutineDto::class.java
    }

    override fun getQuery(): Query {
        return FirestorePaths.routines(session.requireUserId())
                .orderBy(FirestoreFields.NAME)
    }

    override fun getTag(): String {
        return "UserRoutinesStore"
    }

    override fun decorateItem(item: RoutineDto) {
        decorator.decorate(item)
    }

    // Events

    override fun getCollectionStoreItemAddedEvent(position: Int,
                                                  item: RoutineDto,
                                                  hasPendingWrites: Boolean,
                                                  fromCache: Boolean): ColStoreItemAddedEvent<RoutineDto> {
        return ColStoreRoutineAddedEvent(position, item, hasPendingWrites, fromCache)
    }

    override fun getCollectionStoreItemModifiedEvent(oldPosition: Int,
                                                     newPosition: Int,
                                                     item: RoutineDto,
                                                     hasPendingWrites: Boolean,
                                                     fromCache: Boolean): ColStoreItemModifiedEvent<RoutineDto> {
        return ColStoreRoutineModifiedEvent(oldPosition, newPosition, item, hasPendingWrites, fromCache)
    }

    override fun getCollectionStoreItemRemovedEvent(position: Int,
                                                    item: RoutineDto,
                                                    hasPendingWrites: Boolean,
                                                    fromCache: Boolean): ColStoreItemRemovedEvent<RoutineDto> {
        return ColStoreRoutineRemovedEvent(position, item, hasPendingWrites, fromCache)
    }

    override fun getCollectionStoreItemLoadedEvent(items: List<RoutineDto>?,
                                                   error: Throwable?,
                                                   fromCache: Boolean): ColStoreItemsLoadedEvent<RoutineDto> {
        return ColStoreRoutinesLoadedEvent(items, error, fromCache)
    }
}