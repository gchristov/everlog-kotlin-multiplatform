package com.everlog.android.common.test

import com.everlog.android.common.analytics.Analytics

class FakeAnalytics : Analytics {
    val events = mutableListOf<LoggedEvent>()
    val screens = mutableListOf<String>()

    override fun log(event: String, vararg params: Pair<String, Any?>) {
        events += LoggedEvent(event, params.toMap())
    }

    override fun screenViewed(screen: String) {
        screens += screen
    }

    fun names(): List<String> = events.map { it.name }

    fun named(event: String): List<LoggedEvent> = events.filter { it.name == event }
}

data class LoggedEvent(val name: String, val params: Map<String, Any?> = emptyMap())
