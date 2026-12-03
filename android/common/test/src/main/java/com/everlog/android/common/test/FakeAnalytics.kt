package com.everlog.android.common.test

import com.everlog.android.common.analytics.Analytics

class FakeAnalytics : Analytics {
    val events = mutableListOf<LoggedEvent>()
    val screens = mutableListOf<String>()
    val userIds = mutableListOf<String?>()

    override fun log(event: String, vararg params: Pair<String, Any?>) {
        events += LoggedEvent(event, params.toMap())
    }

    override fun screenViewed(screen: String) {
        screens += screen
    }

    override fun identify(userId: String?) {
        userIds += userId
    }

    fun names(): List<String> = events.map { it.name }

    // Each event as its name and the parameters sent (nulls aren't), e.g. "set_completed source=screen timed=false"
    fun logged(): List<String> = events.map { event ->
        val sent = event.params.filterValues { it != null }
        (listOf(event.name) + sent.map { (key, value) -> "$key=$value" }).joinToString(" ")
    }

    fun named(event: String): List<LoggedEvent> = events.filter { it.name == event }
}

data class LoggedEvent(val name: String, val params: Map<String, Any?> = emptyMap())
