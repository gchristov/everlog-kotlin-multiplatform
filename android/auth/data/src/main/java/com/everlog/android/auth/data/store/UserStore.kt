package com.everlog.android.auth.data.store

import com.everlog.android.common.kotlin.di.TestLab
import android.content.Intent
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.everlog.android.auth.data.ProLostHook
import com.everlog.android.auth.data.UserSession
import com.everlog.android.auth.data.isPro
import com.everlog.android.auth.data.model.UserDto
import com.everlog.android.common.data.store.FirestoreDocumentStore
import com.everlog.android.common.data.store.events.DocStoreItemLoadedEvent
import com.everlog.android.common.firebase.FirestorePaths
import com.everlog.android.common.kotlin.AppBroadcasts
import com.everlog.android.common.kotlin.AppContext
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.Query

// The user's own document, which keeps the signed-in user up to date as it changes, Pro included
class UserStore(
    private val session: UserSession,
    private val proLostHooks: Set<ProLostHook>,
    testLab: TestLab,
) : FirestoreDocumentStore<UserDto>(testLab) {

    override fun getType(): Class<UserDto> {
        return UserDto::class.java
    }

    override fun getQuery(itemId: String): Query {
        return parentCollection
                .whereEqualTo(FieldPath.documentId(), itemId)
    }

    override fun getParentCollection(): CollectionReference {
        return FirestorePaths.users
    }

    override fun getTag(): String {
        return "UserStore"
    }

    override fun itemReady(item: UserDto) {
        super.itemReady(item)
        val proChanged = session.user()?.isPro() != item.isPro()
        session.updateUser(item)
        if (proChanged) {
            if (!item.isPro()) {
                proLostHooks.forEach { it.onProLost() }
            }
            // Notify interested listeners of subscription change
            LocalBroadcastManager.getInstance(AppContext).sendBroadcast(Intent(AppBroadcasts.PRO_CHANGED))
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
