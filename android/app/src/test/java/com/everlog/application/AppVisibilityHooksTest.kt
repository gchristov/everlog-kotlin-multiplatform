package com.everlog.application

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AppVisibilityHooksTest {

    private var signedIn = true
    private val calls = mutableListOf<String>()
    private val hooks = AppVisibilityHooks(
        isSignedIn = { signedIn },
        refreshRemoteConfig = { calls += "config" },
        cancelUsageReminder = { calls += "cancel reminder" },
        scheduleUsageReminder = { calls += "schedule reminder" },
    )
    private val owner = object : LifecycleOwner {
        override val lifecycle = LifecycleRegistry.createUnsafe(this)
    }

    @Test
    fun `coming to the front cancels the reminder and refreshes Remote Config`() {
        hooks.onStart(owner)

        assertThat(calls).containsExactly("cancel reminder", "config").inOrder()
    }

    @Test
    fun `going to the back schedules the reminder`() {
        hooks.onStop(owner)

        assertThat(calls).containsExactly("schedule reminder")
    }

    @Test
    fun `no reminder without a signed-in user`() {
        signedIn = false

        hooks.onStop(owner)

        assertThat(calls).isEmpty()
    }

    @Test
    fun `follows the process lifecycle`() {
        owner.lifecycle.addObserver(hooks)

        owner.lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_START)
        owner.lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_STOP)

        assertThat(calls).containsExactly("cancel reminder", "config", "schedule reminder").inOrder()
    }
}
