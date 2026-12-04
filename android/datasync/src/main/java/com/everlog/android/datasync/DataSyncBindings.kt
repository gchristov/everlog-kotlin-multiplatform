package com.everlog.data.sync

import com.everlog.application.EverlogApplication
import android.content.Context
import com.everlog.BuildConfig
import com.everlog.android.datasync.DataSync
import com.everlog.android.datasync.SyncTimeoutException
import com.everlog.android.datasync.SyncReport
import com.everlog.android.datasync.PreferencesSyncRecords
import com.everlog.android.datasync.SyncSettings
import com.everlog.android.datasync.olderMaxAgeMillis
import com.everlog.android.datasync.maxAgeMillis
import com.everlog.android.common.kotlin.AppContext
import com.everlog.config.AppConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.util.concurrent.TimeUnit

// The app's one DataSync. Its syncs run in their own scope, so one finishes after the screen that started it closes.
object AppDataSync {

    // A single document's source name ends in its id, e.g. "globalExercise/<uuid>", left out so they count together
    private fun reportSync(report: SyncReport) = EverlogApplication.graph.analytics.log(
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

    // Named after the full history it used to be for, kept so the console's value still applies
    private const val OLDER_MAX_AGE_DAYS_KEY = "data_sync_full_history_max_age_days"

    val instance: DataSync by lazy {
        val config = AppConfig.configuration
        DataSync(
            records = PreferencesSyncRecords(AppContext.getSharedPreferences(PreferencesSyncRecords.FILE, Context.MODE_PRIVATE)),
            settings = SyncSettings(
                maxAgeMillis = { maxAgeMillis(BuildConfig.DEBUG, EverlogApplication.graph.remoteConfig.long("data_sync_max_age_minutes"), AppConfig.DATA_SYNC_MAX_AGE_MINUTES) },
                olderMaxAgeMillis = {
                    olderMaxAgeMillis(EverlogApplication.graph.remoteConfig.long(OLDER_MAX_AGE_DAYS_KEY), AppConfig.DATA_SYNC_OLDER_MAX_AGE_DAYS)
                },
                timeoutMillis = TimeUnit.SECONDS.toMillis(config.dataSyncTimeoutSeconds),
                chunkSize = config.dataSyncChunkSize,
            ),
            clock = System::currentTimeMillis,
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
            report = ::reportSync,
        )
    }
}
