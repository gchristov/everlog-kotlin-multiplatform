package com.everlog.android.common.logging

import android.content.Context
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.hypertrack.hyperlog.HyperLog
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import timber.log.Timber
import java.util.concurrent.TimeUnit

/**
 * Sends the app's Timber logs to Crashlytics, and keeps a day of them on the device with Hyperlog.
 */
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class, binding = binding<ErrorReports>())
@Inject
class RealErrorReports(private val context: Context) : ErrorReports {

    private var isTestLabRun: () -> Boolean = { false }

    fun initialize(isTestLabRun: () -> Boolean) {
        this.isTestLabRun = isTestLabRun
        crashlytics().setCrashlyticsCollectionEnabled(true)
        tagTestLabRun()
        Timber.plant(CrashlyticsTree())
        HyperLog.initialize(context, TimeUnit.HOURS.toSeconds(24).toInt())
        HyperLog.setLogLevel(Log.VERBOSE)
        Timber.plant(HyperlogTree())
    }

    override fun identify(userId: String?) {
        crashlytics().setUserId(userId.orEmpty())
        crashlytics().setCustomKey(KEY_USER_ID, userId.orEmpty())
        // Test Lab can set its flag after the app process has started (seen on Play pre-launch devices), so check
        // again once the user is known
        tagTestLabRun()
    }

    private fun tagTestLabRun() {
        if (isTestLabRun()) crashlytics().setCustomKey("is_firebase_test_lab_run", true)
    }

    private fun crashlytics() = FirebaseCrashlytics.getInstance()

    private companion object {
        const val KEY_USER_ID = "user_id"
    }
}
