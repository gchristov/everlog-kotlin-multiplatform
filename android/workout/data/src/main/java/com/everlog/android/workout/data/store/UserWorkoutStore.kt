package com.everlog.android.workout.data.store

import com.everlog.android.common.kotlin.di.TestLab
import com.everlog.android.auth.data.UserSession
import com.everlog.android.auth.data.requireUserId
import com.everlog.android.common.data.store.FirestoreDocumentStore
import com.everlog.android.common.data.store.events.DocStoreItemLoadedEvent
import com.everlog.android.common.firebase.FirestorePaths
import com.everlog.android.template.data.store.RoutineDecorator
import com.everlog.android.workout.data.model.WorkoutDto
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.Query

class UserWorkoutStore(
    private val session: UserSession,
    private val decorator: RoutineDecorator,
    testLab: TestLab,
) : FirestoreDocumentStore<WorkoutDto>(testLab) {

    override fun getType(): Class<WorkoutDto> {
        return WorkoutDto::class.java
    }

    override fun getQuery(itemId: String): Query {
        return parentCollection
                .whereEqualTo(FieldPath.documentId(), itemId)
    }

    override fun getParentCollection(): CollectionReference {
        return FirestorePaths.workouts(session.requireUserId())
    }

    override fun getTag(): String {
        return "UserWorkoutStore"
    }

    override fun decorateItem(item: WorkoutDto) {
        item.routine?.let { decorator.decorate(it) }
    }

    // Events

    override fun getDocumentStoreItemLoadedEvent(item: WorkoutDto?,
                                                 hasPendingWrites: Boolean,
                                                 fromCache: Boolean,
                                                 error: Throwable?): DocStoreItemLoadedEvent<WorkoutDto?> {
        return DocStoreWorkoutLoadedEvent(item, hasPendingWrites, fromCache, error)
    }
}