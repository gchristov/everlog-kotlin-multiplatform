package com.everlog.android.onboarding.data

import com.everlog.android.common.persistence.PreferencesManager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

// A new account that hasn't been through onboarding yet, e.g. because the app was closed during it. Set and cleared by
// whichever screen opens onboarding. Kept under the key it has always had.
@SingleIn(AppScope::class)
@Inject
class OnboardingState : PreferencesManager() {

    fun onboardingPending(): Boolean = getPreference(KEY, false)

    fun setOnboardingPending(value: Boolean) = savePreference(value, KEY)

    fun clear() = removePreference(KEY)

    private companion object {
        const val KEY = "ONBOARDING_PENDING"
    }
}
