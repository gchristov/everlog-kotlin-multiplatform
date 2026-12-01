package com.everlog.android.workout.data.store

import com.everlog.android.common.data.model.workout.WorkoutDto
import com.everlog.android.common.data.store.events.ColStoreItemAddedEvent
import com.everlog.android.common.data.store.events.ColStoreItemModifiedEvent
import com.everlog.android.common.data.store.events.ColStoreItemRemovedEvent
import com.everlog.android.common.data.store.events.ColStoreItemsLoadedEvent
import com.everlog.android.common.data.store.events.DocStoreItemLoadedEvent

// Events posted by the workout stores, both the Firestore and the in-memory ones

class DocStoreWorkoutLoadedEvent internal constructor(item: WorkoutDto?,
                                                        hasPendingWrites: Boolean,
                                                        fromCache: Boolean,
                                                        error: Throwable?) : DocStoreItemLoadedEvent<WorkoutDto?>(item, hasPendingWrites, fromCache, error)

class ColStoreWorkoutAddedEvent internal constructor(position: Int,
                                                       item: WorkoutDto,
                                                       hasPendingWrites: Boolean,
                                                       fromCache: Boolean) : ColStoreItemAddedEvent<WorkoutDto>(position, item, hasPendingWrites, fromCache)

class ColStoreWorkoutModifiedEvent internal constructor(oldPosition: Int,
                                                          newPosition: Int,
                                                          item: WorkoutDto,
                                                          hasPendingWrites: Boolean,
                                                          fromCache: Boolean) : ColStoreItemModifiedEvent<WorkoutDto>(oldPosition, newPosition, item, hasPendingWrites, fromCache)

class ColStoreWorkoutRemovedEvent internal constructor(position: Int,
                                                         item: WorkoutDto,
                                                         hasPendingWrites: Boolean,
                                                         fromCache: Boolean) : ColStoreItemRemovedEvent<WorkoutDto>(position, item, hasPendingWrites, fromCache)

class ColStoreWorkoutsLoadedEvent internal constructor(items: List<WorkoutDto>?,
                                                         error: Throwable?,
                                                         fromCache: Boolean) : ColStoreItemsLoadedEvent<WorkoutDto>(items, error, fromCache)
