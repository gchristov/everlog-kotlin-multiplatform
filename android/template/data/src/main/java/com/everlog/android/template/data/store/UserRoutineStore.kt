package com.everlog.android.template.data.store

import com.everlog.android.common.kotlin.di.TestLab
import com.everlog.android.auth.data.UserSession
import com.everlog.android.auth.data.requireUserId
import com.everlog.android.common.data.store.FirestoreDocumentStore
import com.everlog.android.common.data.store.events.DocStoreItemLoadedEvent
import com.everlog.android.common.firebase.FirestorePaths
import com.everlog.android.template.data.model.RoutineDto
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.Query

class UserRoutineStore(
    private val session: UserSession,
    private val decorator: RoutineDecorator,
    testLab: TestLab,
) : FirestoreDocumentStore<RoutineDto>(testLab) {

    override fun getType(): Class<RoutineDto> {
        return RoutineDto::class.java
    }

    override fun getQuery(itemId: String): Query {
        return parentCollection
                .whereEqualTo(FieldPath.documentId(), itemId)
    }

    override fun getParentCollection(): CollectionReference {
        return FirestorePaths.routines(session.requireUserId())
    }

    override fun getTag(): String {
        return "UserRoutineStore"
    }

    override fun decorateItem(item: RoutineDto) {
        decorator.decorate(item)
    }

    // Events

    override fun getDocumentStoreItemLoadedEvent(item: RoutineDto?,
                                                 hasPendingWrites: Boolean,
                                                 fromCache: Boolean,
                                                 error: Throwable?): DocStoreItemLoadedEvent<RoutineDto?> {
        return DocStoreRoutineLoadedEvent(item, hasPendingWrites, fromCache, error)
    }
}