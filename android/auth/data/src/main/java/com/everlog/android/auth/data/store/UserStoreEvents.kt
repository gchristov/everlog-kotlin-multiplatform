package com.everlog.android.auth.data.store

import com.everlog.android.auth.data.model.UserDto
import com.everlog.android.common.data.store.events.DocStoreItemLoadedEvent

// What the app's user store sends when the signed-in user's document loads or changes
class DocStoreUserLoadedEvent(
    item: UserDto?,
    hasPendingWrites: Boolean,
    fromCache: Boolean,
    error: Throwable?,
) : DocStoreItemLoadedEvent<UserDto?>(item, hasPendingWrites, fromCache, error)
