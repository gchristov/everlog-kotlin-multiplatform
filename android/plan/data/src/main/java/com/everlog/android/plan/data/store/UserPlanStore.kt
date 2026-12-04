package com.everlog.android.plan.data.store

import com.everlog.android.common.kotlin.di.TestLab
import com.everlog.android.template.data.store.RoutineDecorator
import com.everlog.android.auth.data.UserSession
import com.everlog.android.plan.data.model.PlanDto
import com.everlog.android.common.data.store.FirestoreDocumentStore
import com.everlog.android.common.data.store.events.DocStoreItemLoadedEvent
import com.everlog.android.common.firebase.FirestorePaths
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.Query

class UserPlanStore(
    private val session: UserSession,
    private val decorator: RoutineDecorator,
    testLab: TestLab,
) : FirestoreDocumentStore<PlanDto>(testLab) {

    override fun getType(): Class<PlanDto> {
        return PlanDto::class.java
    }

    override fun getQuery(itemId: String): Query {
        return parentCollection
                .whereEqualTo(FieldPath.documentId(), itemId)
    }

    override fun getParentCollection(): CollectionReference {
        return FirestorePaths.plans
    }

    override fun getTag(): String {
        return "UserPlanStore"
    }

    override fun decorateItem(item: PlanDto) {
        PlanDecorator(session, decorator).decoratePlan(item)
    }

    // Events

    override fun getDocumentStoreItemLoadedEvent(item: PlanDto?,
                                                 hasPendingWrites: Boolean,
                                                 fromCache: Boolean,
                                                 error: Throwable?): DocStoreItemLoadedEvent<PlanDto?> {
        return DocStorePlanLoadedEvent(item, hasPendingWrites, fromCache, error)
    }
}