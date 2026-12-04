package com.everlog.application.features

import com.everlog.BuildConfig
import com.everlog.android.common.kotlin.AppVersion
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class AppBuildVersion : AppVersion {
    override val name: String = BuildConfig.VERSION_NAME

    override val code: Int = BuildConfig.VERSION_CODE
}
