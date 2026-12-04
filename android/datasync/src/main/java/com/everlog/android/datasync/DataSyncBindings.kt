package com.everlog.android.datasync

import android.content.Context
import com.everlog.android.common.analytics.Analytics
import com.everlog.android.common.kotlin.AppBuild
import com.everlog.android.common.remoteconfig.RemoteConfig
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.util.concurrent.TimeUnit

// The app's one DataSync. Its syncs run in their own scope, so one finishes after the screen that started it closes.
@ContributesTo(AppScope::class)
@BindingContainer
object DataSyncBindings {

    // Remote Config's data_sync_max_age_minutes when it has none
    private const val MAX_AGE_MINUTES = 60L

    // Remote Config's data_sync_full_history_max_age_days when it has none. Named after the full history it used to
    // be for, kept so the console's value still applies.
    private const val OLDER_MAX_AGE_DAYS = 7L
    private const val OLDER_MAX_AGE_DAYS_KEY = "data_sync_full_history_max_age_days"

    // Per server read: a weak signal shows the cache, or Unavailable when nothing is cached, rather than loading for long
    private const val TIMEOUT_SECONDS = 20L

    // Workouts per server read when syncing a full history
    private const val CHUNK_SIZE = 200

    @Provides
    @SingleIn(AppScope::class)
    fun dataSync(context: Context, remoteConfig: RemoteConfig, analytics: Analytics, build: AppBuild): DataSync = DataSync(
        records = PreferencesSyncRecords(context.getSharedPreferences(PreferencesSyncRecords.FILE, Context.MODE_PRIVATE)),
        settings = SyncSettings(
            maxAgeMillis = { maxAgeMillis(build.isDebug, remoteConfig.long("data_sync_max_age_minutes"), MAX_AGE_MINUTES) },
            olderMaxAgeMillis = { olderMaxAgeMillis(remoteConfig.long(OLDER_MAX_AGE_DAYS_KEY), OLDER_MAX_AGE_DAYS) },
            timeoutMillis = TimeUnit.SECONDS.toMillis(TIMEOUT_SECONDS),
            chunkSize = CHUNK_SIZE,
        ),
        clock = System::currentTimeMillis,
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
        report = { report -> log(analytics, report) },
    )

    // A single document's source name ends in its id, e.g. "globalExercise/<uuid>", left out so they count together
    private fun log(analytics: Analytics, report: SyncReport) = analytics.log(
        "data_synced",
        "collection" to report.source.substringBefore('/'),
        "work" to report.work,
        "documents" to report.documents,
        "duration_ms" to report.durationMillis,
        "outcome" to when (report.failure) {
            null -> "synced"
            is SyncTimeoutException -> "timed_out"
            else -> "failed"
        },
    )
}
