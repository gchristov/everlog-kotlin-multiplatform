package com.everlog.application.features

import android.content.Context
import com.everlog.BuildConfig
import com.everlog.R
import com.everlog.android.auth.data.AuthConfig
import com.everlog.utils.device.DeviceUtils
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class AppAuthConfig(private val context: Context) : AuthConfig {
    override val googleWebClientId: String
        get() = context.getString(R.string.default_web_client_id)

    override val isDebugBuild: Boolean = BuildConfig.DEBUG

    override fun isTestLabDevice(): Boolean = DeviceUtils.isFirebaseTestLabFlagSet()
}
