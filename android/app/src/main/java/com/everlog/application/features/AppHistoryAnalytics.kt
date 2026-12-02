package com.everlog.application.features

import com.everlog.android.history.ui.HistoryAnalytics
import com.everlog.android.history.ui.HistoryScreenNames
import com.everlog.managers.analytics.AnalyticsManager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
class AppHistoryAnalytics : HistoryAnalytics {
    override fun screenViewed() = AnalyticsManager.manager.screenName(HistoryScreenNames.HISTORY_V2)
}
