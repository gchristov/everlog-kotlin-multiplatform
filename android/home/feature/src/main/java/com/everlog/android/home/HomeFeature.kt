package com.everlog.android.home

import com.everlog.android.home.data.model.HomeNotification

interface HomeConfig {
    // The banner Remote Config sets for Home, if any
    fun notification(): HomeNotification?

    val appVersionCode: Int
}

// The names analytics already has for Home's tabs
object HomeScreenNames {
    const val WEEK = "screen_week"

    // The Compose tab, so its views tell apart from the old one's
    const val WEEK_V2 = "screen_week_v2"
    const val WORKOUTS_V2 = "screen_workouts_v2"
    const val ACTIVITY = "screen_activity"
    const val HOME = "screen_home"
}
