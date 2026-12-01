package com.everlog.android.plan.data.store

import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.common.data.store.events.ColStoreItemAddedEvent
import com.everlog.android.common.data.store.events.ColStoreItemModifiedEvent
import com.everlog.android.common.data.store.events.ColStoreItemRemovedEvent
import com.everlog.android.common.data.store.events.ColStoreItemsLoadedEvent
import com.everlog.android.common.data.store.events.DocStoreItemLoadedEvent

// Events posted by the plan stores, both the Firestore and the in-memory ones

class DocStorePlanLoadedEvent internal constructor(item: PlanDto?,
                                                     hasPendingWrites: Boolean,
                                                     fromCache: Boolean,
                                                     error: Throwable?) : DocStoreItemLoadedEvent<PlanDto?>(item, hasPendingWrites, fromCache, error)

class ColStorePlanAddedEvent internal constructor(position: Int,
                                                    item: PlanDto,
                                                    hasPendingWrites: Boolean,
                                                    fromCache: Boolean) : ColStoreItemAddedEvent<PlanDto>(position, item, hasPendingWrites, fromCache)

class ColStorePlanModifiedEvent internal constructor(oldPosition: Int,
                                                       newPosition: Int,
                                                       item: PlanDto,
                                                       hasPendingWrites: Boolean,
                                                       fromCache: Boolean) : ColStoreItemModifiedEvent<PlanDto>(oldPosition, newPosition, item, hasPendingWrites, fromCache)

class ColStorePlanRemovedEvent internal constructor(position: Int,
                                                      item: PlanDto,
                                                      hasPendingWrites: Boolean,
                                                      fromCache: Boolean) : ColStoreItemRemovedEvent<PlanDto>(position, item, hasPendingWrites, fromCache)

class ColStorePlansLoadedEvent internal constructor(items: List<PlanDto>?,
                                                      error: Throwable?,
                                                      fromCache: Boolean) : ColStoreItemsLoadedEvent<PlanDto>(items, error, fromCache)
