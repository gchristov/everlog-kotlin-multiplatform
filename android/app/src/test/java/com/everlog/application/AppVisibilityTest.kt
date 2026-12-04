package com.everlog.application

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import com.everlog.android.common.kotlin.AppVisibilityHook
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AppVisibilityTest {

    private val calls = mutableListOf<String>()

    private fun hook(name: String) = object : AppVisibilityHook {
        override fun onForeground() {
            calls += "$name front"
        }

        override fun onBackground() {
            calls += "$name back"
        }
    }

    private val owner = object : LifecycleOwner {
        override val lifecycle = LifecycleRegistry.createUnsafe(this)
    }

    @Test
    fun `every hook runs as the app comes to the front and goes to the back`() {
        owner.lifecycle.addObserver(AppVisibility(setOf(hook("reminder"), hook("config"))))

        owner.lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_START)
        owner.lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_STOP)

        assertThat(calls).containsExactly("reminder front", "config front", "reminder back", "config back").inOrder()
    }

    @Test
    fun `a hook can leave either out`() {
        val onlyFront = object : AppVisibilityHook {
            override fun onForeground() {
                calls += "front"
            }
        }
        owner.lifecycle.addObserver(AppVisibility(setOf(onlyFront)))

        owner.lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_START)
        owner.lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_STOP)

        assertThat(calls).containsExactly("front")
    }
}
