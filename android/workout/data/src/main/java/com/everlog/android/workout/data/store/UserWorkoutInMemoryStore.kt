package com.everlog.android.workout.data.store

import com.everlog.android.common.data.model.workout.WorkoutDto
import com.everlog.android.common.data.store.InMemoryDocumentStore
import com.everlog.android.common.data.store.events.DocStoreItemLoadedEvent
import com.everlog.android.template.data.store.RoutineDecorator

/**
 * [UserWorkoutStore] for Firebase Test Lab runs, kept in memory.
 */
class UserWorkoutInMemoryStore : InMemoryDocumentStore<WorkoutDto>() {

    override fun getType(): Class<WorkoutDto> {
        return WorkoutDto::class.java
    }

    override fun getCollection(): String {
        return UserWorkoutsInMemoryStore.COLLECTION
    }

    override fun decorateItem(item: WorkoutDto) {
        item.routine?.let { RoutineDecorator().decorate(it) }
    }

    override fun getDocumentStoreItemLoadedEvent(item: WorkoutDto?,
                                                 hasPendingWrites: Boolean,
                                                 fromCache: Boolean,
                                                 error: Throwable?): DocStoreItemLoadedEvent<WorkoutDto?> {
        return DocStoreWorkoutLoadedEvent(item, hasPendingWrites, fromCache, error)
    }
}
