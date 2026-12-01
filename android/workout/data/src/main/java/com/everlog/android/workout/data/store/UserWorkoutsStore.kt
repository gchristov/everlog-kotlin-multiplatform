package com.everlog.android.workout.data.store

import com.everlog.android.auth.data.requireUserId
import com.everlog.android.auth.data.UserSession
import com.everlog.android.common.data.model.workout.WorkoutDto
import com.everlog.android.common.firebase.FirestoreFields
import com.everlog.android.common.firebase.FirestorePaths
import com.everlog.android.common.data.store.FirestoreCollectionStore
import com.everlog.android.common.data.store.events.ColStoreItemAddedEvent
import com.everlog.android.common.data.store.events.ColStoreItemModifiedEvent
import com.everlog.android.common.data.store.events.ColStoreItemRemovedEvent
import com.everlog.android.common.data.store.events.ColStoreItemsLoadedEvent
import com.everlog.android.template.data.store.RoutineDecorator
import com.google.firebase.firestore.Query

class UserWorkoutsStore(private val session: UserSession) : FirestoreCollectionStore<WorkoutDto>() {

    override fun getType(): Class<WorkoutDto> {
        return WorkoutDto::class.java
    }

    override fun getQuery(): Query {
        return FirestorePaths.workouts(session.requireUserId())
                .orderBy(FirestoreFields.CREATED_DATE, Query.Direction.DESCENDING)
    }

    override fun getTag(): String {
        return "UserWorkoutsStore"
    }

    override fun decorateItem(item: WorkoutDto) {
        item.routine?.let { RoutineDecorator().decorate(it) }
    }

    // Events

    override fun getCollectionStoreItemAddedEvent(position: Int,
                                                  item: WorkoutDto,
                                                  hasPendingWrites: Boolean,
                                                  fromCache: Boolean): ColStoreItemAddedEvent<WorkoutDto> {
        return ColStoreWorkoutAddedEvent(position, item, hasPendingWrites, fromCache)
    }

    override fun getCollectionStoreItemModifiedEvent(oldPosition: Int,
                                                     newPosition: Int,
                                                     item: WorkoutDto,
                                                     hasPendingWrites: Boolean,
                                                     fromCache: Boolean): ColStoreItemModifiedEvent<WorkoutDto> {
        return ColStoreWorkoutModifiedEvent(oldPosition, newPosition, item, hasPendingWrites, fromCache)
    }

    override fun getCollectionStoreItemRemovedEvent(position: Int,
                                                    item: WorkoutDto,
                                                    hasPendingWrites: Boolean,
                                                    fromCache: Boolean): ColStoreItemRemovedEvent<WorkoutDto> {
        return ColStoreWorkoutRemovedEvent(position, item, hasPendingWrites, fromCache)
    }

    override fun getCollectionStoreItemLoadedEvent(items: List<WorkoutDto>?,
                                                   error: Throwable?,
                                                   fromCache: Boolean): ColStoreItemsLoadedEvent<WorkoutDto> {
        return ColStoreWorkoutsLoadedEvent(items, error, fromCache)
    }
}