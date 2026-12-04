package com.everlog.android.plan.data.store

import com.everlog.android.template.data.store.RoutineDecorator
import com.everlog.android.auth.data.requireUserId
import com.everlog.android.auth.data.UserSession
import com.everlog.android.common.firebase.FirestoreFields
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.common.data.store.FirestoreCollectionStore
import com.everlog.android.common.data.store.events.ColStoreItemAddedEvent
import com.everlog.android.common.data.store.events.ColStoreItemModifiedEvent
import com.everlog.android.common.data.store.events.ColStoreItemRemovedEvent
import com.everlog.android.common.data.store.events.ColStoreItemsLoadedEvent
import com.everlog.android.common.firebase.FirestorePaths
import com.google.firebase.firestore.Query

class UserPlansStore(private val session: UserSession, private val decorator: RoutineDecorator) : FirestoreCollectionStore<PlanDto>() {

    override fun getType(): Class<PlanDto> {
        return PlanDto::class.java
    }

    override fun getQuery(): Query {
        return FirestorePaths.plans
                .whereEqualTo(FirestoreFields.CREATED_BY_USER_ID, session.requireUserId())
                .orderBy(FirestoreFields.NAME)
    }

    override fun getTag(): String {
        return "UserPlansStore"
    }

    override fun decorateItem(item: PlanDto) {
        PlanDecorator(session, decorator).decoratePlan(item)
    }

    // Events

    override fun getCollectionStoreItemAddedEvent(position: Int,
                                                  item: PlanDto,
                                                  hasPendingWrites: Boolean,
                                                  fromCache: Boolean): ColStoreItemAddedEvent<PlanDto> {
        return ColStorePlanAddedEvent(position, item, hasPendingWrites, fromCache)
    }

    override fun getCollectionStoreItemModifiedEvent(oldPosition: Int,
                                                     newPosition: Int,
                                                     item: PlanDto,
                                                     hasPendingWrites: Boolean,
                                                     fromCache: Boolean): ColStoreItemModifiedEvent<PlanDto> {
        return ColStorePlanModifiedEvent(oldPosition, newPosition, item, hasPendingWrites, fromCache)
    }

    override fun getCollectionStoreItemRemovedEvent(position: Int,
                                                    item: PlanDto,
                                                    hasPendingWrites: Boolean,
                                                    fromCache: Boolean): ColStoreItemRemovedEvent<PlanDto> {
        return ColStorePlanRemovedEvent(position, item, hasPendingWrites, fromCache)
    }

    override fun getCollectionStoreItemLoadedEvent(items: List<PlanDto>?,
                                                   error: Throwable?,
                                                   fromCache: Boolean): ColStoreItemsLoadedEvent<PlanDto> {
        return ColStorePlansLoadedEvent(items, error, fromCache)
    }
}