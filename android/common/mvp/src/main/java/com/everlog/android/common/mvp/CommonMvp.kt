package com.everlog.android.common.mvp

import com.everlog.android.common.analytics.Analytics
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo

// What the MVP bases read from the app's graph, through appGraph<CommonMvpGraph>()
@ContributesTo(AppScope::class)
interface CommonMvpGraph {
    val analytics: Analytics
}
