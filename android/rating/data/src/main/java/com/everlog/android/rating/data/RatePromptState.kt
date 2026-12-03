package com.everlog.android.rating.data

import com.everlog.android.common.persistence.PreferencesManager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

/**
 * The rating prompt's progress: qualifying actions since the last prompt, the last one counted, how many prompts there
 * have been and when the last one was. Kept under the keys the app has always used, so saved progress carries on.
 */
@SingleIn(AppScope::class)
@Inject
class RatePromptState : PreferencesManager() {

    private enum class PreferenceKeys {
        RATE_PROMPT_ACTIONS_SINCE_LAST,
        RATE_PROMPT_LAST_ACTION_ID,
        RATE_PROMPT_COUNT,
        RATE_PROMPT_LAST_DATE,
    }

    fun actionsSinceLast(): Int = getPreference(PreferenceKeys.RATE_PROMPT_ACTIONS_SINCE_LAST.name, 0)

    fun lastActionId(): String? = getPreference(PreferenceKeys.RATE_PROMPT_LAST_ACTION_ID.name, null as String?)

    fun setActionRecorded(actionsSinceLast: Int, actionId: String) {
        savePreference(actionsSinceLast, PreferenceKeys.RATE_PROMPT_ACTIONS_SINCE_LAST.name)
        savePreference(actionId, PreferenceKeys.RATE_PROMPT_LAST_ACTION_ID.name)
    }

    fun count(): Int = getPreference(PreferenceKeys.RATE_PROMPT_COUNT.name, 0)

    fun lastDate(): Long = getPreference(PreferenceKeys.RATE_PROMPT_LAST_DATE.name, -1L)

    fun setLaunched(count: Int, date: Long) {
        savePreference(count, PreferenceKeys.RATE_PROMPT_COUNT.name)
        savePreference(date, PreferenceKeys.RATE_PROMPT_LAST_DATE.name)
        savePreference(0, PreferenceKeys.RATE_PROMPT_ACTIONS_SINCE_LAST.name)
    }

    // On signing out, as the next user starts afresh
    fun clear() {
        val editor = getPreferences().edit()
        PreferenceKeys.entries.forEach { editor.remove(it.name) }
        editor.apply()
    }
}
