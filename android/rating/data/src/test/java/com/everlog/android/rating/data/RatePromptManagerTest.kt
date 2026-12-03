package com.everlog.android.rating.data

import com.everlog.android.common.test.InMemorySharedPreferences
import com.everlog.android.common.test.install
import com.everlog.android.common.test.uninstall
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId
import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test

class RatePromptManagerTest {

    private val manager = RatePromptManager(RatePromptState(), RatePromptPacing(actionGoals = listOf(3, 3, 4), cooldownMillis = 30L * 24 * 60 * 60 * 1000))
    private var nextActionId = 0

    private fun recordAction(now: Long) = manager.recordAction("action-${nextActionId++}", now)

    @Before
    fun setUp() {
        InMemorySharedPreferences.install()
    }

    @After
    fun tearDown() {
        InMemorySharedPreferences.uninstall()
    }

    @Test
    fun `is due on the third action`() {
        val now = at(2026, 9, 1)

        assertThat(recordAction(now)).isFalse()
        assertThat(recordAction(now)).isFalse()
        assertThat(recordAction(now)).isTrue()
    }

    @Test
    fun `numbers prompts from 1`() {
        val now = at(2026, 9, 1)

        assertThat(manager.promptLaunched(now)).isEqualTo(1)
        assertThat(manager.promptLaunched(now)).isEqualTo(2)
    }

    @Test
    fun `launching a prompt restarts the count towards the next one`() {
        repeat(3) { recordAction(at(2026, 9, 1)) }
        manager.promptLaunched(at(2026, 9, 1))

        repeat(2) { recordAction(at(2026, 10, 5)) }
        assertThat(manager.isDue(at(2026, 10, 5))).isFalse()
        assertThat(recordAction(at(2026, 10, 5))).isTrue()
    }

    @Test
    fun `actions within the cooldown still count once it's over`() {
        repeat(3) { recordAction(at(2026, 9, 1)) }
        manager.promptLaunched(at(2026, 9, 1))

        repeat(5) { recordAction(at(2026, 9, 10)) }
        assertThat(manager.isDue(at(2026, 9, 10))).isFalse()
        assertThat(manager.isDue(at(2026, 10, 1))).isTrue()
    }

    @Test
    fun `stays due when a prompt couldn't be launched`() {
        repeat(3) { recordAction(at(2026, 9, 1)) }

        // e.g. the user left the screen before the dialog launched
        assertThat(recordAction(at(2026, 9, 2))).isTrue()
    }

    @Test
    fun `logging out starts again from the first prompt`() {
        repeat(3) { recordAction(at(2026, 9, 1)) }
        manager.promptLaunched(at(2026, 9, 1))

        manager.clear()

        assertThat(manager.promptLaunched(at(2026, 9, 1))).isEqualTo(1)
    }

    @Test
    fun `the same action only counts once`() {
        val now = at(2026, 9, 1)

        // e.g. workout details recreated on rotation, reporting the same workout again
        repeat(3) { assertThat(manager.recordAction("workout_completed:abc", now)).isFalse() }

        assertThat(recordAction(now)).isFalse()
        assertThat(recordAction(now)).isTrue()
    }

    @Test
    fun `a repeated action is still due, so a recreated screen can prompt`() {
        val now = at(2026, 9, 1)
        recordAction(now)
        recordAction(now)
        manager.recordAction("workout_completed:abc", now)

        assertThat(manager.recordAction("workout_completed:abc", now)).isTrue()
    }
}

// 9am on the day, in the device's time zone
private fun at(year: Int, month: Int, day: Int): Long =
    LocalDateTime.of(year, month, day, 9, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
