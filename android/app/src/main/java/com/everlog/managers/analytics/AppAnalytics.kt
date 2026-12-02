package com.everlog.managers.analytics

import android.content.Context
import android.os.Bundle
import com.everlog.BuildConfig
import com.everlog.android.common.analytics.Analytics
import com.everlog.utils.device.DeviceUtils
import com.google.firebase.analytics.FirebaseAnalytics
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import timber.log.Timber

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class, binding = binding<Analytics>())
@Inject
class AppAnalytics(context: Context) : Analytics {

    private val firebase = FirebaseAnalytics.getInstance(context)

    private var enabled = true

    // Only release builds send analytics, except nightlies, and never from Firebase Test Lab. Collection is off in the
    // manifest, so nothing is sent before this runs.
    fun initialize() {
        setEnabled(
            BuildConfig.BUILD_TYPE == "release" &&
                !BuildConfig.VERSION_NAME.contains("-nightly") &&
                !DeviceUtils.isFirebaseTestLabRun(),
        )
    }

    private fun setEnabled(enabled: Boolean) {
        Timber.tag(TAG).i("Analytics enabled: %s", enabled)
        this.enabled = enabled
        firebase.setAnalyticsCollectionEnabled(enabled)
        if (enabled) clearLegacyUserProperties()
    }

    override fun log(event: String, vararg params: Pair<String, Any?>) {
        Timber.tag(TAG).i("%s", (listOf(event) + params.map { (key, value) -> "$key=$value" }).joinToString(" "))
        if (canLog()) firebase.logEvent(event, bundleOf(params))
    }

    // Firebase ignores screen views while the app is in the background, so events from there (e.g. the workout
    // notification) have none
    override fun screenViewed(screen: String) {
        Timber.tag(TAG).i("Screen viewed: %s", screen)
        if (!canLog()) return
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.SCREEN_NAME, screen)
        bundle.putString(FirebaseAnalytics.Param.SCREEN_CLASS, screen)
        firebase.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
    }

    fun identify(userId: String?) {
        Timber.tag(TAG).i("User identified: %s", userId)
        if (!canLog()) return
        firebase.setUserId(userId)
        firebase.setUserProperty(PROPERTY_USER_ID, userId)
        firebase.logEvent("user_identify", Bundle().apply { putString(PROPERTY_USER_ID, userId) })
    }

    // Test Lab can set its flag after the app process has started (seen on Play pre-launch devices), so initialize()
    // alone misses those runs. Check again before logging and turn analytics off for the rest of the run.
    private fun canLog(): Boolean {
        if (enabled && DeviceUtils.isFirebaseTestLabRun()) setEnabled(false)
        return enabled
    }

    private fun bundleOf(params: Array<out Pair<String, Any?>>): Bundle {
        val bundle = Bundle()
        for ((key, value) in params) {
            when (val sent = firebaseValue(value)) {
                is String -> bundle.putString(key, sent)
                is Long -> bundle.putLong(key, sent)
                is Double -> bundle.putDouble(key, sent)
                null -> if (value != null) Timber.tag(TAG).w("Not sent: %s=%s", key, value)
            }
        }
        return bundle
    }

    // Versions before 2.11.0 set the user's email and name as user properties, which Firebase keeps on the device until
    // cleared. They're PII, so they're cleared on every start. Setting a user property to null removes it.
    private fun clearLegacyUserProperties() {
        firebase.setUserProperty("email", null)
        firebase.setUserProperty("displayName", null)
    }

    private companion object {
        const val TAG = "Analytics"
        const val PROPERTY_USER_ID = "userId"
    }
}

/**
 * A parameter's value as Firebase takes it: text, a whole number (Long) or a decimal (Double). Booleans go as 1 or 0,
 * as Firebase has none. Anything else isn't sent.
 */
internal fun firebaseValue(value: Any?): Any? = when (value) {
    is String -> value
    is Boolean -> if (value) 1L else 0L
    is Int -> value.toLong()
    is Long -> value
    // Through its text, so 62.3f goes as 62.3 rather than 62.29999923706055
    is Float -> value.toString().toDouble()
    is Double -> value
    else -> null
}
