package com.everlog.android.template.data.store

import com.everlog.android.common.data.store.events.ColStoreItemAddedEvent
import com.everlog.android.common.data.store.events.ColStoreItemModifiedEvent
import com.everlog.android.common.data.store.events.ColStoreItemRemovedEvent
import com.everlog.android.common.data.store.events.ColStoreItemsLoadedEvent
import com.everlog.android.common.data.store.events.DocStoreItemLoadedEvent
import com.everlog.android.template.data.model.RoutineDto

// Events posted by the routine stores, both the Firestore and the in-memory ones

class DocStoreRoutineLoadedEvent internal constructor(item: RoutineDto?,
                                                        hasPendingWrites: Boolean,
                                                        fromCache: Boolean,
                                                        error: Throwable?) : DocStoreItemLoadedEvent<RoutineDto?>(item, hasPendingWrites, fromCache, error)

class ColStoreRoutineAddedEvent internal constructor(position: Int,
                                                       item: RoutineDto,
                                                       hasPendingWrites: Boolean,
                                                       fromCache: Boolean) : ColStoreItemAddedEvent<RoutineDto>(position, item, hasPendingWrites, fromCache)

class ColStoreRoutineModifiedEvent internal constructor(oldPosition: Int,
                                                          newPosition: Int,
                                                          item: RoutineDto,
                                                          hasPendingWrites: Boolean,
                                                          fromCache: Boolean) : ColStoreItemModifiedEvent<RoutineDto>(oldPosition, newPosition, item, hasPendingWrites, fromCache)

class ColStoreRoutineRemovedEvent internal constructor(position: Int,
                                                         item: RoutineDto,
                                                         hasPendingWrites: Boolean,
                                                         fromCache: Boolean) : ColStoreItemRemovedEvent<RoutineDto>(position, item, hasPendingWrites, fromCache)

class ColStoreRoutinesLoadedEvent internal constructor(items: List<RoutineDto>?,
                                                         error: Throwable?,
                                                         fromCache: Boolean) : ColStoreItemsLoadedEvent<RoutineDto>(items, error, fromCache)
