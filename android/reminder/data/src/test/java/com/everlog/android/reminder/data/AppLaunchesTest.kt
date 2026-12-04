package com.everlog.android.reminder.data

import com.everlog.android.common.test.InMemorySharedPreferences
import com.everlog.android.common.test.install
import com.everlog.android.common.test.uninstall
import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.util.Calendar

class AppLaunchesTest {

    private lateinit var launches: AppLaunches

    @Before
    fun setUp() {
        InMemorySharedPreferences.install()
        launches = AppLaunches()
    }

    @After
    fun tearDown() {
        InMemorySharedPreferences.uninstall()
    }

    private fun at(day: Int, hour: Int) = Calendar.getInstance().apply {
        clear()
        set(2026, Calendar.DECEMBER, day, hour, 0)
    }.timeInMillis

    @Test
    fun `the first launch is remembered and counted`() {
        launches.launch(now = at(1, 9))

        assertThat(launches.firstLaunchAt()).isEqualTo(at(1, 9))
        assertThat(launches.lastActiveAt()).isEqualTo(at(1, 9))
        assertThat(launches.launchCount()).isEqualTo(1)
        assertThat(launches.consecutiveDays()).isEqualTo(1)
    }

    @Test
    fun `launches on following days count as consecutive`() {
        launches.launch(now = at(1, 22))
        launches.launch(now = at(2, 7))
        launches.launch(now = at(3, 7))

        assertThat(launches.launchCount()).isEqualTo(3)
        assertThat(launches.daysSinceLastLaunch()).isEqualTo(1)
        assertThat(launches.consecutiveDays()).isEqualTo(3)
    }

    @Test
    fun `a launch on the same day changes nothing but the count`() {
        launches.launch(now = at(1, 9))
        launches.launch(now = at(1, 20))

        assertThat(launches.launchCount()).isEqualTo(2)
        assertThat(launches.daysSinceLastLaunch()).isEqualTo(0)
        assertThat(launches.consecutiveDays()).isEqualTo(1)
    }

    @Test
    fun `a gap of days starts the run again`() {
        launches.launch(now = at(1, 9))
        launches.launch(now = at(2, 9))
        launches.launch(now = at(5, 9))

        assertThat(launches.daysSinceLastLaunch()).isEqualTo(3)
        assertThat(launches.consecutiveDays()).isEqualTo(1)
        assertThat(launches.firstLaunchAt()).isEqualTo(at(1, 9))
    }

    @Test
    fun `other activity moves the last active date on without counting a launch`() {
        launches.launch(now = at(1, 9))

        launches.recordActivity(at(3, 18))

        assertThat(launches.lastActiveAt()).isEqualTo(at(3, 18))
        assertThat(launches.launchCount()).isEqualTo(1)
    }

    @Test
    fun `signing out clears everything`() {
        launches.launch(now = at(1, 9))

        launches.clear()

        assertThat(launches.firstLaunchAt()).isEqualTo(-1)
        assertThat(launches.lastActiveAt()).isEqualTo(-1)
        assertThat(launches.launchCount()).isEqualTo(0)
    }
}
