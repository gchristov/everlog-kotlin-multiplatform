package com.everlog.data.datastores

import com.everlog.android.auth.data.store.UserDeviceStore
import com.everlog.application.EverlogApplication

// The device store, for the push code
object AppDatastore {
    @JvmStatic
    fun deviceStore(): UserDeviceStore = EverlogApplication.graph.authStores.deviceStore()
}
