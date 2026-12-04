package com.everlog.application

import androidx.lifecycle.ProcessLifecycleOwner
import android.app.Application
import com.everlog.android.common.kotlin.AppContext
import com.everlog.android.common.kotlin.di.GraphOwner
import com.everlog.config.AppConfig
import com.jakewharton.threetenabp.AndroidThreeTen
import dev.zacsweers.metro.createGraphFactory

class EverlogApplication : Application(), GraphOwner {

    companion object {
        // For the code that can't have its dependencies passed in yet
        @JvmStatic
        lateinit var graph: AppGraph
            private set
    }

    override val dependencyGraph: Any
        get() = graph

    override fun onCreate() {
        super.onCreate()
        AppContext = this
        graph = createGraphFactory<AppGraph.Factory>().create(this)
        AndroidThreeTen.init(this)
        AppConfig.configuration.configureApp()
        ProcessLifecycleOwner.get().lifecycle.addObserver(
            AppVisibilityHooks(
                isSignedIn = { graph.userSession.user() != null },
                refreshRemoteConfig = graph.remoteConfig::refresh,
                cancelUsageReminder = graph.usageReminders::cancel,
                scheduleUsageReminder = { graph.usageReminders.schedule() },
            )
        )
    }
}
