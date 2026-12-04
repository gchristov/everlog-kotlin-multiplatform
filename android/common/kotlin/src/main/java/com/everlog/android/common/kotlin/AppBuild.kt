package com.everlog.android.common.kotlin

// The installed app's build, which the app binds from its BuildConfig
interface AppBuild {
    val versionName: String

    val versionCode: Int

    val isDebug: Boolean
}
