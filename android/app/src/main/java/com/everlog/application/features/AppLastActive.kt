package com.everlog.application.features

import com.everlog.android.reminder.data.LastActive
import com.everlog.managers.apprate.AppLaunchManager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import java.util.Date

// The launch counters keep when the user was last in the app
@ContributesBinding(AppScope::class)
@Inject
class AppLastActive : LastActive {
    override fun at(): Long = AppLaunchManager.manager.lastActiveDate()

    override fun record(now: Long) = AppLaunchManager.manager.recordActivity(Date(now))
}
