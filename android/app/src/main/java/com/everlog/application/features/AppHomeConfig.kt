package com.everlog.application.features

import com.everlog.android.common.remoteconfig.json
import com.everlog.android.common.remoteconfig.RemoteConfig
import com.everlog.BuildConfig
import com.everlog.android.home.HomeConfig
import com.everlog.android.home.data.model.HomeNotification
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class AppHomeConfig(private val remoteConfig: RemoteConfig) : HomeConfig {
    override fun notification(): HomeNotification? = remoteConfig.json("notification_home")

    override val appVersionCode: Int = BuildConfig.VERSION_CODE
}
