package com.everlog.application

import androidx.lifecycle.ProcessLifecycleOwner
import android.app.Application
import com.everlog.android.auth.data.store.AuthStores
import com.everlog.android.common.kotlin.AppContext
import com.everlog.android.common.kotlin.di.GraphOwner
import com.everlog.android.plan.data.store.PlanStores
import com.everlog.android.template.data.store.RoutineDecorator
import com.everlog.android.template.data.store.TemplateStores
import com.everlog.android.workout.data.store.WorkoutStores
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
        AuthStores.session = graph.userSession
        AuthStores.proLostHooks = graph.proLostHooks
        RoutineDecorator.exerciseLookup = lazy {
            graph.exerciseLookup.apply {
                onLateArrival {
                    TemplateStores.redecorate()
                    WorkoutStores.redecorate()
                    PlanStores.redecorate()
                }
            }
        }
        TemplateStores.session = graph.userSession
        WorkoutStores.session = graph.userSession
        PlanStores.session = graph.userSession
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
