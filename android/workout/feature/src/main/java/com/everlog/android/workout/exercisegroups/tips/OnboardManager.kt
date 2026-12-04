package com.everlog.android.workout.exercisegroups.tips

import com.everlog.android.common.persistence.PreferencesManager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

// Whether each screen tip was seen. A tip's key is the name it's saved under, so it never changes.
@SingleIn(AppScope::class)
@Inject
class OnboardManager : PreferencesManager() {

    fun setSeenOnboard(key: String, value: Boolean) = savePreference(value, key)

    fun seenOnboard(key: String): Boolean = getPreference(key, false)
}
