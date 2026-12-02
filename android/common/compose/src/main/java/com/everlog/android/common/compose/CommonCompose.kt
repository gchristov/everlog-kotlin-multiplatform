package com.everlog.android.common.compose

/**
 * What the Compose bases need from the app. The app implements it and registers it in `EverlogApplication.onCreate`,
 * as with the features' dependencies (see `android/README.md`).
 */
interface CommonComposeDependencies {
    fun hasUser(): Boolean
}

object CommonCompose {
    lateinit var dependencies: CommonComposeDependencies
}
