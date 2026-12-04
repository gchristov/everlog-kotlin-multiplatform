package com.everlog.android.auth

import com.everlog.android.onboarding.data.OnboardingState
import com.everlog.android.reminder.data.UsageReminders
import com.everlog.android.auth.data.Authentication
import com.everlog.android.common.navigation.Navigator
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo

// What the login screens get from the app's graph, through appGraph<AuthGraph>()
@ContributesTo(AppScope::class)
interface AuthGraph {
    val authentication: Authentication

    val navigator: Navigator

    val onboardingState: OnboardingState

    val usageReminders: UsageReminders
}
