package com.everlog.application

import com.everlog.android.home.data.AppUpdateCooldown
import com.everlog.android.rating.data.RatePromptManager
import com.everlog.android.common.analytics.Analytics
import com.everlog.android.common.analytics.RealAnalytics
import com.everlog.android.common.logging.RealErrorReports
import android.content.Context
import com.everlog.android.auth.data.UserSession
import com.everlog.android.common.navigation.Navigator
import com.everlog.android.exercise.data.ExerciseImageStorage
import com.everlog.android.exercise.data.ExerciseLookup
import com.everlog.android.home.data.HomeNotifications
import com.everlog.android.plan.data.PlanProgress
import com.everlog.android.settings.data.RealUserSettings
import com.everlog.android.settings.data.UserSettings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides

// What the app hands to the features, one of each for the app's lifetime. The modules contribute their bindings.
@DependencyGraph(AppScope::class)
interface AppGraph {
    val userSettings: UserSettings

    // The same instance, for the session flags only the class has
    val realUserSettings: RealUserSettings

    val userSession: UserSession

    val planProgress: PlanProgress

    val homeNotifications: HomeNotifications

    val exerciseImageStorage: ExerciseImageStorage

    val exerciseLookup: ExerciseLookup

    val navigator: Navigator

    // For the app's own code that can't have it passed in yet
    val analytics: Analytics

    // To turn analytics on at startup
    val realAnalytics: RealAnalytics

    // To clear the app update's cooldown on signing out
    val appUpdateCooldown: AppUpdateCooldown

    // To clear the rating prompt's progress on signing out
    val ratePrompts: RatePromptManager

    // To set up error reports at startup
    val realErrorReports: RealErrorReports

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides application: Context): AppGraph
    }
}
