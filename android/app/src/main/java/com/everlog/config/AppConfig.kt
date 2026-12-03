package com.everlog.config

import androidx.core.content.ContextCompat
import com.everlog.BuildConfig
import com.everlog.R
import com.everlog.android.workoutbuilder.data.WorkoutBuilderDefaults
import com.everlog.android.workoutbuilder.data.model.ExerciseGroupDto
import com.everlog.managers.RemoteConfigManager
import com.everlog.utils.device.DeviceUtils
import com.everlog.application.EverlogApplication
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings

class AppConfig {

    val defaultRestTimeSeconds = ExerciseGroupDto.DEFAULT_REST_TIME_SECONDS
    val defaultExerciseTimeSeconds = WorkoutBuilderDefaults.EXERCISE_TIME_SECONDS

    val maxExerciseSets = WorkoutBuilderDefaults.MAX_EXERCISE_SETS

    // Qualifying actions needed before each rating prompt, from any trigger. Its size caps the prompts.
    val ratePromptActionGoals = listOf(3, 3, 4)
    // Play doesn't publish its quota. Asking more often likely gets silently skipped, wasting a prompt.
    val ratePromptCooldownDays = 30
    // Shorter workouts are likely tests or accidental saves
    val ratePromptMinWorkoutMinutes = 5

    val appUpdateRepromptDelayDays = 7

    // All-time history is read from the cache, so nothing may be evicted: Firestore's default is 100 MB,
    // after which it drops the least recently used documents
    val firestoreCacheSizeBytes = 1024L * 1024 * 1024

    // Per server read: a weak signal shows the cache, or Unavailable when nothing is cached, rather than loading for long
    val dataSyncTimeoutSeconds = 20L
    // Workouts per server read when syncing a full history
    val dataSyncChunkSize = 200
    // The workouts each due sync reads again: the 1RM window set suggestions use (90 days). Older ones sync with the full history, weekly.
    val workoutSyncMonths = 3

    companion object {

        @JvmField
        val configuration = AppConfig()

        // Remote Config's data_sync_max_age_minutes when it has none
        const val DATA_SYNC_MAX_AGE_MINUTES = 60L

        // Remote Config's data_sync_full_history_max_age_days when it has none
        const val DATA_SYNC_OLDER_MAX_AGE_DAYS = 7L
    }

    fun configureApp() {
        configureFirestore()
        configureAnalytics()
        configureErrorReports()
        refreshRemoteConfig()
    }

    // Settings only apply before Firestore's first use, so this runs first
    private fun configureFirestore() {
        // Only on request (-PfirestoreLogging=true): it logs every document, which slows syncs of a long history past
        // their timeout
        FirebaseFirestore.setLoggingEnabled(BuildConfig.FIRESTORE_LOGGING)
        FirebaseFirestore.getInstance().firestoreSettings = firestoreSettings {
            setLocalCacheSettings(persistentCacheSettings { setSizeBytes(firestoreCacheSizeBytes) })
        }
        // Without an index, a cache query by date reads every cached document of the collection, which takes tens of
        // seconds on a long history. The SDK builds indexes in the background for the queries that need them.
        FirebaseFirestore.getInstance().persistentCacheIndexManager?.enableIndexAutoCreation()
    }

    private fun configureErrorReports() {
        EverlogApplication.graph.realErrorReports.initialize(isTestLabRun = DeviceUtils::isFirebaseTestLabRun)
        // Whoever signed in before this launch; signing in and out later tell error reports themselves
        EverlogApplication.graph.userSession.user()?.id?.let { EverlogApplication.graph.realErrorReports.identify(it) }
    }

    // Screens opened before Home, like onboarding's, read the flags too, so they can't wait for Home's refresh
    private fun refreshRemoteConfig() {
        RemoteConfigManager.manager.refreshAppConfig()
    }

    private fun configureAnalytics() {
        // Only release builds send analytics, except nightlies
        EverlogApplication.graph.realAnalytics.initialize(
            enabled = BuildConfig.BUILD_TYPE == "release" && !BuildConfig.VERSION_NAME.contains("-nightly"),
            isTestLabRun = DeviceUtils::isFirebaseTestLabRun,
        )
        // Whoever signed in before this launch; signing in and out later tell analytics themselves
        EverlogApplication.graph.userSession.user()?.id?.let { EverlogApplication.graph.analytics.identify(it) }
    }
}