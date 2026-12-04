package com.everlog.application

import com.everlog.android.workout.data.WorkoutManager
import com.everlog.android.auth.data.store.AuthStores
import com.everlog.android.datasync.DataSync
import com.everlog.android.onboarding.data.OnboardingState
import com.everlog.android.reminder.data.UsageReminders
import com.everlog.android.common.remoteconfig.RemoteConfig
import com.everlog.android.auth.data.Authentication
import com.everlog.android.auth.data.LoginState
import com.everlog.android.common.analytics.Analytics
import com.everlog.android.common.analytics.RealAnalytics
import com.everlog.android.common.logging.RealErrorReports
import android.content.Context
import com.everlog.android.auth.data.UserSession
import com.everlog.android.common.navigation.Navigator
import com.everlog.android.plan.data.PlanProgress
import com.everlog.android.settings.data.UserSettings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides

// What the app hands to the features, one of each for the app's lifetime. The modules contribute their bindings.
@DependencyGraph(AppScope::class)
interface AppGraph {
    val userSettings: UserSettings

    // Whether a new account still has onboarding to do, for the splash
    val onboardingState: OnboardingState

    val userSession: UserSession

    val planProgress: PlanProgress


    val navigator: Navigator

    // For the app's own code that can't have it passed in yet
    val analytics: Analytics

    // For the startup refresh and DataSync's max ages
    val remoteConfig: RemoteConfig

    // Set as the app goes to the back, cancelled as it comes to the front
    val usageReminders: UsageReminders

    // To turn analytics on at startup
    val realAnalytics: RealAnalytics

    // For the end-to-end tests' repositories
    val dataSync: DataSync

    // For the end-to-end tests, which set and check the ongoing workout
    val workoutManager: WorkoutManager

    // Signing in and out, for the splash and the code that can't have it passed in yet
    val authentication: Authentication

    // Whether someone finished signing in
    val loginState: LoginState

    // The device store, for the push code
    val authStores: AuthStores

    // To set up error reports at startup
    val realErrorReports: RealErrorReports

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides application: Context): AppGraph
    }
}
