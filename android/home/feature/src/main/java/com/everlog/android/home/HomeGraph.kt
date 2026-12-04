package com.everlog.android.home

import com.everlog.android.workout.data.notification.OngoingWorkoutNotification
import com.everlog.android.workout.data.OngoingWorkoutRepository
import com.everlog.android.auth.data.store.AuthStores
import com.everlog.android.plan.data.store.PlanStores
import com.everlog.android.template.data.store.TemplateStores
import com.everlog.android.workout.data.store.WorkoutStores
import com.everlog.android.reminder.data.AppLaunches
import com.everlog.android.common.kotlin.di.SignedIn
import com.everlog.android.common.kotlin.AppBuild
import com.everlog.android.exercise.data.ExerciseImageStorage
import com.everlog.android.home.data.AppUpdateCooldown
import com.everlog.android.common.analytics.Analytics
import com.everlog.android.auth.data.UserSession
import com.everlog.android.common.navigation.Navigator
import com.everlog.android.home.data.HomeNotifications
import com.everlog.android.home.data.workouts.LoadTemplateHistoryUseCase
import com.everlog.android.home.data.workouts.LoadWorkoutsTabListsUseCase
import com.everlog.android.plan.data.PlanProgress
import com.everlog.android.settings.data.UserSettings
import com.everlog.android.workout.data.WorkoutRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo

// What Home's tabs get from the app's graph, through appGraph<HomeGraph>()
@ContributesTo(AppScope::class)
interface HomeGraph {
    val userSettings: UserSettings

    val userSession: UserSession

    val planProgress: PlanProgress

    val homeNotifications: HomeNotifications

    val appBuild: AppBuild

    val analytics: Analytics

    val exerciseImageStorage: ExerciseImageStorage

    val appUpdateCooldown: AppUpdateCooldown

    val navigator: Navigator

    val workoutRepository: WorkoutRepository

    val loadWorkoutsTabLists: LoadWorkoutsTabListsUseCase

    val loadTemplateHistory: LoadTemplateHistoryUseCase

    val ongoingWorkoutRepository: OngoingWorkoutRepository

    val ongoingWorkoutNotification: OngoingWorkoutNotification

    val appLaunches: AppLaunches

    val workoutStores: WorkoutStores

    val templateStores: TemplateStores

    val planStores: PlanStores

    val authStores: AuthStores

    val signedIn: SignedIn
}
