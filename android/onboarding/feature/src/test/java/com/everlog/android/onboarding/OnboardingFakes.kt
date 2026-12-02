package com.everlog.android.onboarding

import com.everlog.android.common.kotlin.WeightUnit
import com.everlog.android.onboarding.OnboardingSettings

internal class FakeOnboardingSettings : OnboardingSettings {
    var savedUnit: WeightUnit? = null
    var savedWeeklyGoal: Int? = null

    override fun setWeightUnit(unit: WeightUnit) {
        savedUnit = unit
    }

    override fun setWeeklyWorkoutsGoal(count: Int) {
        savedWeeklyGoal = count
    }
}
