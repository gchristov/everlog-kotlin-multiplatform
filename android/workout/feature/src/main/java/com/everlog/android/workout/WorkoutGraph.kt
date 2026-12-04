package com.everlog.android.workout

import com.everlog.android.common.kotlin.di.TestLab
import com.everlog.android.common.kotlin.di.SignedIn
import com.everlog.android.workout.exercisegroups.tips.OnboardManager
import com.everlog.android.template.data.store.TemplateStores
import com.everlog.android.workout.data.store.WorkoutStores
import com.everlog.android.common.analytics.Analytics
import com.everlog.android.common.navigation.Navigator
import com.everlog.android.exercise.data.ExerciseRepository
import com.everlog.android.settings.data.UserSettings
import com.everlog.android.template.data.session.OngoingPlanRepository
import com.everlog.android.workout.data.OngoingWorkoutRepository
import com.everlog.android.workout.data.prefill.LoadPrefillSourcesUseCase
import com.everlog.android.workout.log.WorkoutLogAlerts
import com.everlog.android.workout.log.WorkoutLogNotification
import com.everlog.android.workout.setsuggestions.SetSuggestionsSettings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo

// What the workout screens and service get from the app's graph, through appGraph<WorkoutGraph>()
@ContributesTo(AppScope::class)
interface WorkoutGraph {
    val userSettings: UserSettings

    val ongoingWorkoutRepository: OngoingWorkoutRepository

    val loadPrefillSources: LoadPrefillSourcesUseCase

    // The user's own exercises as they change, so the workout shows a rename straight away
    val exerciseRepository: ExerciseRepository

    val ongoingPlanRepository: OngoingPlanRepository

    // WorkoutService's notification, which the app runs
    val workoutLogNotification: WorkoutLogNotification

    val workoutLogAlerts: WorkoutLogAlerts

    val setSuggestionsSettings: SetSuggestionsSettings

    val workoutStats: WorkoutStats

    val workoutDialogs: WorkoutDialogs

    val navigator: Navigator

    val analytics: Analytics

    val workoutStores: WorkoutStores

    val templateStores: TemplateStores

    val onboardManager: OnboardManager

    val signedIn: SignedIn

    val testLab: TestLab
}
