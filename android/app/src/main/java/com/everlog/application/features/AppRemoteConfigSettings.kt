package com.everlog.application.features

import com.everlog.BuildConfig
import com.everlog.R
import com.everlog.android.common.remoteconfig.RemoteConfigSettings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class AppRemoteConfigSettings : RemoteConfigSettings {
    override val defaultsResId: Int = R.xml.firebase_remote_config_defaults

    override val isDebugBuild: Boolean = BuildConfig.DEBUG
}
