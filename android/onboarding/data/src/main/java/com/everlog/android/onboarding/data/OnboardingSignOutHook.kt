package com.everlog.android.onboarding.data

import com.everlog.android.auth.data.SignOutHook
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

// The next user's onboarding is their own
@ContributesIntoSet(AppScope::class)
@Inject
class OnboardingSignOutHook(private val state: OnboardingState) : SignOutHook {
    override fun onSignedOut() = state.clear()
}
