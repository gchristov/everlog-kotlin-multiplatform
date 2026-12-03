package com.everlog.android.rating.data

import java.util.concurrent.TimeUnit

/**
 * Decides whether the user is due a rating prompt, whatever asked.
 *
 * Each prompt needs the next goal in [actionGoals] of qualifying actions since the previous one, and at least
 * [cooldownMillis] since it. Once every goal has been used, the user is never asked again.
 */
class RatePromptPacing(
    // Its size caps the prompts
    private val actionGoals: List<Int> = listOf(3, 3, 4),
    // Play doesn't publish its quota. Asking more often likely gets silently skipped, wasting a prompt.
    private val cooldownMillis: Long = TimeUnit.DAYS.toMillis(30),
) {
    fun isDue(actionsSinceLastPrompt: Int, promptsSoFar: Int, lastPromptDate: Long, now: Long): Boolean {
        val goal = actionGoals.getOrNull(promptsSoFar) ?: return false
        if (actionsSinceLastPrompt < goal) {
            return false
        }
        return lastPromptDate <= 0 || now - lastPromptDate >= cooldownMillis
    }
}
