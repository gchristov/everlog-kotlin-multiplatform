package com.everlog.android.common.remoteconfig

import com.everlog.android.common.kotlin.AppVisibilityHook
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

// Fresh values each time the app comes to the front
@ContributesIntoSet(AppScope::class)
@Inject
class RemoteConfigVisibilityHook(private val remoteConfig: RemoteConfig) : AppVisibilityHook {
    override fun onForeground() = remoteConfig.refresh()
}
