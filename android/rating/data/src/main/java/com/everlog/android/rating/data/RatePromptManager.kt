package com.everlog.android.rating.data

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

/**
 * Keeps the rating prompt's progress, shared by whatever asks for it: qualifying actions since the last prompt, how
 * many prompts there have been, and when the last one was.
 */
@SingleIn(AppScope::class)
class RatePromptManager(private val state: RatePromptState, private val pacing: RatePromptPacing) {

    @Inject
    constructor(state: RatePromptState) : this(state, RatePromptPacing())

    /**
     * Counts a qualifying action towards the next prompt, and returns whether the prompt is now due. An action
     * reported again with the same [actionId] isn't counted twice.
     */
    fun recordAction(actionId: String, now: Long): Boolean {
        if (actionId != state.lastActionId()) {
            state.setActionRecorded(state.actionsSinceLast() + 1, actionId)
        }
        return isDue(now)
    }

    fun isDue(now: Long): Boolean {
        return pacing.isDue(
            actionsSinceLastPrompt = state.actionsSinceLast(),
            promptsSoFar = state.count(),
            lastPromptDate = state.lastDate(),
            now = now,
        )
    }

    /**
     * Records that the prompt was launched, starting the count towards the next one. Returns which prompt this was,
     * starting at 1.
     */
    fun promptLaunched(now: Long): Int {
        val promptNumber = state.count() + 1
        state.setLaunched(promptNumber, now)
        return promptNumber
    }

    fun clear() = state.clear()
}
