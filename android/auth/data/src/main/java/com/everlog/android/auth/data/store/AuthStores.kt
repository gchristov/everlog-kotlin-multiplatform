package com.everlog.android.auth.data.store

import com.everlog.android.common.kotlin.di.TestLab
import com.everlog.android.auth.data.ProLostHook
import com.everlog.android.auth.data.UserSession
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

// The signed-in user's document and device stores, one of each until destroy()
@SingleIn(AppScope::class)
@Inject
class AuthStores(
    private val session: UserSession,
    private val proLostHooks: Set<ProLostHook>,
    private val testLab: TestLab,
) {
    private var user: UserStore? = null
    private var device: UserDeviceStore? = null

    @Synchronized
    fun userStore(): UserStore = user ?: UserStore(session, proLostHooks, testLab).also { user = it }

    @Synchronized
    fun deviceStore(): UserDeviceStore = device ?: UserDeviceStore(session, testLab).also { device = it }

    @Synchronized
    fun destroy() {
        user?.destroy()
        user = null
        device?.destroy()
        device = null
    }
}
