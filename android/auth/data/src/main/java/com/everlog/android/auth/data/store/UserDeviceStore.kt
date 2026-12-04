package com.everlog.android.auth.data.store

import com.everlog.android.common.kotlin.di.TestLab
import com.everlog.android.auth.data.UserSession
import com.everlog.android.auth.data.requireUserId
import com.everlog.android.auth.data.model.DeviceDto
import com.everlog.android.common.data.store.FirestoreDocumentStore
import com.everlog.android.common.data.store.events.DocStoreItemLoadedEvent
import com.everlog.android.common.firebase.FirestorePaths
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.Query

class UserDeviceStore(private val session: UserSession, testLab: TestLab) : FirestoreDocumentStore<DeviceDto>(testLab) {

    override fun getType(): Class<DeviceDto> {
        return DeviceDto::class.java
    }

    override fun getQuery(itemId: String): Query {
        return parentCollection
                .whereEqualTo(FieldPath.documentId(), itemId)
    }

    override fun getParentCollection(): CollectionReference {
        return FirestorePaths.devices(session.requireUserId())
    }

    override fun getTag(): String {
        return "UserDeviceStore"
    }

    // Events

    override fun getDocumentStoreItemLoadedEvent(item: DeviceDto?,
                                                 hasPendingWrites: Boolean,
                                                 fromCache: Boolean,
                                                 error: Throwable?): DocStoreItemLoadedEvent<DeviceDto?> {
        return DocStoreDeviceLoadedEvent(item, hasPendingWrites, fromCache, error)
    }

    class DocStoreDeviceLoadedEvent internal constructor(item: DeviceDto?,
                                                           hasPendingWrites: Boolean,
                                                           fromCache: Boolean,
                                                           error: Throwable?) : DocStoreItemLoadedEvent<DeviceDto?>(item, hasPendingWrites, fromCache, error)
}