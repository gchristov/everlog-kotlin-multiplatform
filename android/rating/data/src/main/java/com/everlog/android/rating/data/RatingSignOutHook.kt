package com.everlog.android.rating.data

import com.everlog.android.auth.data.SignOutHook
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

// The next user starts the rating prompt's pacing afresh
@ContributesIntoSet(AppScope::class)
@Inject
class RatingSignOutHook(private val prompts: RatePromptManager) : SignOutHook {
    override fun onSignedOut() {
        prompts.clear()
    }
}
