package com.everlog.application.features

import com.everlog.BuildConfig
import com.everlog.android.common.kotlin.AppBuild
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class AppBuildConfig : AppBuild {
    override val versionName: String = BuildConfig.VERSION_NAME

    override val versionCode: Int = BuildConfig.VERSION_CODE

    override val isDebug: Boolean = BuildConfig.DEBUG
}
