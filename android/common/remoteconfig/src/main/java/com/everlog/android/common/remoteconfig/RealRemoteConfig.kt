package com.everlog.android.common.remoteconfig

import com.everlog.android.common.kotlin.AppBroadcasts
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import android.content.Intent
import android.content.Context
import com.everlog.android.common.kotlin.AppBuild
import com.everlog.android.common.analytics.Analytics
import com.everlog.android.common.persistence.PreferencesManager
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import timber.log.Timber
import java.util.concurrent.TimeUnit

// Firebase keeps the last fetched values on disk, so they're there offline and in a process started by an alarm
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class, binding = binding<RemoteConfig>())
@Inject
class RealRemoteConfig(
    private val context: Context,
    settings: RemoteConfigSettings,
    build: AppBuild,
    private val analytics: Analytics,
) : PreferencesManager(), RemoteConfig {

    private companion object {
        const val TAG = "RemoteConfig"

        // The app's own copy of the values, which earlier versions kept
        const val OLD_COPY_KEY = "REMOTE_CONFIG"
    }

    private val firebase = FirebaseRemoteConfig.getInstance()

    init {
        // Debug builds fetch every time rather than at most hourly
        val fetchInterval = if (build.isDebug) 0L else TimeUnit.HOURS.toSeconds(1)
        firebase.setConfigSettingsAsync(
            FirebaseRemoteConfigSettings.Builder().setMinimumFetchIntervalInSeconds(fetchInterval).build()
        )
        firebase.setDefaultsAsync(settings.defaultsResId)
        removePreference(OLD_COPY_KEY)
    }

    override fun string(key: String): String? = firebase.getString(key).takeUnless { it.isEmpty() }

    // Without a value from the console or the defaults (which load asynchronously), getLong gives 0
    override fun long(key: String): Long? =
        firebase.getValue(key).takeIf { it.source != FirebaseRemoteConfig.VALUE_SOURCE_STATIC }?.asLong()

    override fun refresh() {
        firebase.fetch().addOnCompleteListener { fetch ->
            if (fetch.isSuccessful) {
                analytics.log("remote_config_fetched")
                // Fetched values only apply once activated
                firebase.activate().addOnCompleteListener {
                    Timber.tag(TAG).d("Remote config refreshed")
                    // Screens showing what the values decide, like the feedback entry, read them again
                    LocalBroadcastManager.getInstance(context).sendBroadcast(Intent(AppBroadcasts.REMOTE_CONFIG_REFRESHED))
                }
            } else {
                Timber.tag(TAG).w("Remote config fetch failed: %s", fetch.exception?.message)
            }
        }
    }

    override fun ready(onReady: () -> Unit) {
        firebase.ensureInitialized().addOnCompleteListener { onReady() }
    }
}
