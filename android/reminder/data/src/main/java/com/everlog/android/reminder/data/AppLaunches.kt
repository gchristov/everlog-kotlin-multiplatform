package com.everlog.android.reminder.data

import com.everlog.android.common.persistence.PreferencesManager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * How the app is used: when it was first and last launched, how many times, and on how many days in a row. The last
 * launch also moves on with other activity, so it serves as when the user was last active, which the usage reminder
 * goes by. Kept under the keys these have always had.
 */
@SingleIn(AppScope::class)
@Inject
class AppLaunches : PreferencesManager() {

    private enum class PreferenceKeys {
        FIRST_LAUNCH_DATE,
        LAST_LAUNCH_DATE,
        DAYS_SINCE_LAST_LAUNCH,
        LAUNCH_COUNT,
        CONSECUTIVE_DAYS_LAUNCH_COUNT,
    }

    fun launch(now: Long = System.currentTimeMillis()) {
        if (firstLaunchAt() < 0) {
            savePreference(now, PreferenceKeys.FIRST_LAUNCH_DATE.name)
        } else {
            savePreference(calendarDaysSince(lastActiveAt(), now), PreferenceKeys.DAYS_SINCE_LAST_LAUNCH.name)
        }
        savePreference(now, PreferenceKeys.LAST_LAUNCH_DATE.name)
        savePreference(launchCount() + 1, PreferenceKeys.LAUNCH_COUNT.name)
        val daysSince = daysSinceLastLaunch()
        if (daysSince == 1L) {
            savePreference(consecutiveDays() + 1, PreferenceKeys.CONSECUTIVE_DAYS_LAUNCH_COUNT.name)
        } else if (daysSince > 1) {
            savePreference(1, PreferenceKeys.CONSECUTIVE_DAYS_LAUNCH_COUNT.name)
        }
    }

    // Using the app other than launching it, which doesn't count as a launch
    fun recordActivity(now: Long) = savePreference(now, PreferenceKeys.LAST_LAUNCH_DATE.name)

    fun lastActiveAt(): Long = getPreference(PreferenceKeys.LAST_LAUNCH_DATE.name, -1L)

    fun firstLaunchAt(): Long = getPreference(PreferenceKeys.FIRST_LAUNCH_DATE.name, -1L)

    fun launchCount(): Int = getPreference(PreferenceKeys.LAUNCH_COUNT.name, 0)

    fun daysSinceLastLaunch(): Long = getPreference(PreferenceKeys.DAYS_SINCE_LAST_LAUNCH.name, 0L)

    fun consecutiveDays(): Int = getPreference(PreferenceKeys.CONSECUTIVE_DAYS_LAUNCH_COUNT.name, 1)

    // On signing out, as the next user starts afresh
    fun clear() {
        val editor = getPreferences().edit()
        PreferenceKeys.entries.forEach { editor.remove(it.name) }
        editor.apply()
    }

    // Calendar days, ignoring the time of day; -1 when there's no date
    private fun calendarDaysSince(date: Long, now: Long): Long {
        if (date <= 0) return -1L
        return TimeUnit.DAYS.convert(startOfDay(now) - startOfDay(date), TimeUnit.MILLISECONDS)
    }

    private fun startOfDay(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
