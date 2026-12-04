package com.everlog.android.workout.data.store

import com.everlog.android.common.data.store.InMemoryCollectionStore
import com.everlog.android.common.data.store.events.ColStoreItemsLoadedEvent
import com.everlog.android.template.data.store.RoutineDecorator
import com.everlog.android.workout.data.model.WorkoutDto

/**
 * [UserWorkoutsStore] for Firebase Test Lab runs, kept in memory.
 */
class UserWorkoutsInMemoryStore(private val decorator: RoutineDecorator) : InMemoryCollectionStore<WorkoutDto>() {

    companion object {
        const val COLLECTION = "workouts"
    }

    override fun getCollection(): String {
        return COLLECTION
    }

    override fun getOrder(): Comparator<WorkoutDto> {
        return compareByDescending { it.createdDate }
    }

    override fun decorateItem(item: WorkoutDto) {
        item.routine?.let { decorator.decorate(it) }
    }

    override fun getCollectionStoreItemLoadedEvent(items: List<WorkoutDto>?,
                                                   error: Throwable?,
                                                   fromCache: Boolean): ColStoreItemsLoadedEvent<WorkoutDto> {
        return ColStoreWorkoutsLoadedEvent(items, error, fromCache)
    }
}
