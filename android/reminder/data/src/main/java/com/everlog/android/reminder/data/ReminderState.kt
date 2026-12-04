package com.everlog.android.reminder.data

import com.everlog.android.common.persistence.PreferencesManager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

// Which reminder showed last and when, under the keys they've always had
@SingleIn(AppScope::class)
@Inject
class ReminderState : PreferencesManager() {

    private enum class PreferenceKeys {
        APP_USAGE_LAST_SHOWN_AT,
        APP_USAGE_SHOWN_COUNT,
        APP_USAGE_TRACKED_SINCE,
    }

    fun lastShownAt(): Long = getPreference(PreferenceKeys.APP_USAGE_LAST_SHOWN_AT.name, 0L)

    fun shownCount(): Int = getPreference(PreferenceKeys.APP_USAGE_SHOWN_COUNT.name, 0)

    /**
     * When the reminder's tracking started on this phone, e.g. on the update broadcast. Reset if it's in the future
     * (the clock was wrong, then corrected), otherwise it'd hold reminders back until then.
     */
    fun trackedSince(now: Long): Long {
        val since = getPreference(PreferenceKeys.APP_USAGE_TRACKED_SINCE.name, 0L)
        if (since in 1..now) {
            return since
        }
        savePreference(now, PreferenceKeys.APP_USAGE_TRACKED_SINCE.name)
        return now
    }

    fun setShown(at: Long, count: Int) {
        savePreference(at, PreferenceKeys.APP_USAGE_LAST_SHOWN_AT.name)
        savePreference(count, PreferenceKeys.APP_USAGE_SHOWN_COUNT.name)
    }
}
