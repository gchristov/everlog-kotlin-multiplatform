package com.everlog.application

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.everlog.android.common.kotlin.AppVisibilityHook
import dev.zacsweers.metro.Inject

// Runs every module's hooks as the app comes to the front and goes to the back. Registered with the process lifecycle,
// which only reports activities.
@Inject
class AppVisibility(private val hooks: Set<AppVisibilityHook>) : DefaultLifecycleObserver {

    override fun onStart(owner: LifecycleOwner) = hooks.forEach { it.onForeground() }

    override fun onStop(owner: LifecycleOwner) = hooks.forEach { it.onBackground() }
}
