package com.everlog.data.datastores

import com.everlog.android.auth.data.isPro
import com.everlog.application.EverlogApplication
import android.content.Intent
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.everlog.android.auth.data.model.UserDto
import com.everlog.android.auth.data.store.DocStoreUserLoadedEvent
import com.everlog.android.common.kotlin.AppContext
import com.everlog.android.common.kotlin.AppBroadcasts
import com.everlog.android.settings.data.MuscleGoal
import com.everlog.android.common.data.store.FirestoreDocumentStore
import com.everlog.android.common.data.store.events.DocStoreItemLoadedEvent
import com.everlog.managers.firebase.FirestorePathManager
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.Query

class UserStore : FirestoreDocumentStore<UserDto>() {

    override fun getType(): Class<UserDto> {
        return UserDto::class.java
    }

    override fun getQuery(itemId: String): Query {
        return parentCollection
                .whereEqualTo(FieldPath.documentId(), itemId)
    }

    override fun getParentCollection(): CollectionReference {
        return FirestorePathManager.usersCollection
    }

    override fun getTag(): String {
        return "UserStore"
    }

    override fun itemReady(item: UserDto) {
        super.itemReady(item)
        val proChanged = EverlogApplication.graph.userSession.user()?.isPro() != item.isPro()
        EverlogApplication.graph.userSession.updateUser(item)
        if (proChanged) {
            if (!item.isPro()) {
                checkProDependentFeatures()
            }
            // Notify interested listeners of subscription change
            LocalBroadcastManager.getInstance(AppContext).sendBroadcast(Intent(AppBroadcasts.PRO_CHANGED))
        }
    }

    private fun checkProDependentFeatures() {
        // Make sure to downgrade the user's local muscle goals, if they have a pro-based one set
        if (EverlogApplication.graph.userSettings.muscleGoal().proLocked()) {
            EverlogApplication.graph.userSettings.setMuscleGoal(MuscleGoal.HISTORY)
        }
    }

    // Events

    override fun getDocumentStoreItemLoadedEvent(item: UserDto?,
                                                 hasPendingWrites: Boolean,
                                                 fromCache: Boolean,
                                                 error: Throwable?): DocStoreItemLoadedEvent<UserDto?> {
        return DocStoreUserLoadedEvent(item, hasPendingWrites, fromCache, error)
    }

}
