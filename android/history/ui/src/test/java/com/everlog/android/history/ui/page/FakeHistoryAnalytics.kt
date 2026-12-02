package com.everlog.android.history.ui.page

import com.everlog.android.history.ui.HistoryAnalytics

internal class FakeHistoryAnalytics : HistoryAnalytics {
    var viewed = 0

    override fun screenViewed() {
        viewed++
    }
}
