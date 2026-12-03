package com.everlog.android.settings.data

import com.everlog.android.settings.testfixtures.FakeUserSettings
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SettingsProLostHookTest {

    @Test
    fun `a goal only Pro allows goes back to history`() {
        val settings = FakeUserSettings(goal = MuscleGoal.GROWTH)

        SettingsProLostHook(settings).onProLost()

        assertThat(settings.muscleGoal()).isEqualTo(MuscleGoal.HISTORY)
    }

    @Test
    fun `a goal anyone can have stays`() {
        val settings = FakeUserSettings(goal = MuscleGoal.NONE)

        SettingsProLostHook(settings).onProLost()

        assertThat(settings.muscleGoal()).isEqualTo(MuscleGoal.NONE)
    }
}
