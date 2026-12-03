package com.everlog.android.auth.data.store

import com.everlog.android.auth.data.ProLostHook
import com.everlog.android.auth.data.UserSession

// The signed-in user's document and device stores, one of each until destroy()
object AuthStores {

    // Set by the app at startup, until the app's graph builds the stores
    lateinit var session: UserSession
    lateinit var proLostHooks: Set<ProLostHook>

    private var user: UserStore? = null
    private var device: UserDeviceStore? = null

    @JvmStatic
    @Synchronized
    fun userStore(): UserStore = user ?: UserStore(session, proLostHooks).also { user = it }

    @JvmStatic
    @Synchronized
    fun deviceStore(): UserDeviceStore = device ?: UserDeviceStore(session).also { device = it }

    @JvmStatic
    @Synchronized
    fun destroy() {
        user?.destroy()
        user = null
        device?.destroy()
        device = null
    }
}
