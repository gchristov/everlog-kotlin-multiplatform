package com.everlog.android.common.logging

import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test
import timber.log.Timber

class StackTraceRecorderTest {

    private var recorded: StackTraceRecorder? = null

    // A tree records the way CrashlyticsTree does
    private val tree = object : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            recorded = StackTraceRecorder(message)
        }
    }

    @Before
    fun setUp() {
        Timber.plant(tree)
    }

    @After
    fun tearDown() {
        Timber.uproot(tree)
    }

    @Test
    fun `an error logged through Timber starts at the code that logged it`() {
        Timber.e("Something failed")

        val top = recorded!!.stackTrace.first()
        assertThat(top.className).isEqualTo(StackTraceRecorderTest::class.java.name)
        assertThat(top.methodName).contains("logged through Timber")
        assertThat(recorded!!.message).isEqualTo("Something failed")
    }

    @Test
    fun `one recorded other than through Timber keeps its whole stack trace`() {
        val recorder = StackTraceRecorder("Direct")

        assertThat(recorder.stackTrace.first().className).isEqualTo(StackTraceRecorderTest::class.java.name)
        assertThat(recorder.stackTrace.size).isGreaterThan(1)
    }
}
