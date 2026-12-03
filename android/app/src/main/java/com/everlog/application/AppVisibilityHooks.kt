package com.everlog.application

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

/**
 * What runs as the app comes to the front and goes to the back, whichever screen is showing. Registered with the
 * process lifecycle, which only reports activities: a process started for an alarm or a push runs none of it.
 */
class AppVisibilityHooks(
    private val isSignedIn: () -> Boolean,
    private val refreshRemoteConfig: () -> Unit,
    private val cancelUsageReminder: () -> Unit,
    private val scheduleUsageReminder: () -> Unit,
) : DefaultLifecycleObserver {

    override fun onStart(owner: LifecycleOwner) {
        cancelUsageReminder()
        refreshRemoteConfig()
    }

    // Leaving the app counts as the user's last activity, which the reminder goes by
    override fun onStop(owner: LifecycleOwner) {
        if (isSignedIn()) scheduleUsageReminder()
    }
}
