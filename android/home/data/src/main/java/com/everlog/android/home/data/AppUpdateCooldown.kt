package com.everlog.android.home.data

import com.everlog.android.common.persistence.PreferencesManager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit

/**
 * Which app update the user declined and when, so Home doesn't offer it again for a while. A newer version is offered
 * straight away. Kept under the keys the app has always used, so a decline before this carries on.
 */
@SingleIn(AppScope::class)
@Inject
class AppUpdateCooldown : PreferencesManager() {

    private enum class PreferenceKeys {
        APP_UPDATE_DECLINED_VERSION_CODE,
        APP_UPDATE_DECLINED_DATE,
    }

    fun shouldPrompt(availableVersionCode: Int, now: Date): Boolean {
        if (declinedVersionCode() != availableVersionCode) {
            // Never declined, or a newer version than the one declined is available
            return true
        }
        return calendarDaysSince(declinedDate(), now) >= REPROMPT_DELAY_DAYS
    }

    fun declined(versionCode: Int, now: Date) {
        savePreference(versionCode, PreferenceKeys.APP_UPDATE_DECLINED_VERSION_CODE.name)
        savePreference(now.time, PreferenceKeys.APP_UPDATE_DECLINED_DATE.name)
    }

    // On signing out, as the next user starts afresh
    fun clear() {
        val editor = getPreferences().edit()
        PreferenceKeys.entries.forEach { editor.remove(it.name) }
        editor.apply()
    }

    private fun declinedVersionCode(): Int = getPreference(PreferenceKeys.APP_UPDATE_DECLINED_VERSION_CODE.name, -1)

    private fun declinedDate(): Long = getPreference(PreferenceKeys.APP_UPDATE_DECLINED_DATE.name, -1L)

    private fun calendarDaysSince(date: Long, now: Date): Long {
        if (date <= 0) return -1L
        return TimeUnit.DAYS.convert(startOfDay(now).time - startOfDay(Date(date)).time, TimeUnit.MILLISECONDS)
    }

    private fun startOfDay(date: Date): Date = Calendar.getInstance().apply {
        time = date
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.time

    private companion object {
        const val REPROMPT_DELAY_DAYS = 7
    }
}
