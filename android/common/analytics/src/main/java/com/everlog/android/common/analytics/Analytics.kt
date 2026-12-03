package com.everlog.android.common.analytics

/**
 * Where the app's analytics events go. Code logs its events where they happen, by name, with their parameters.
 *
 * A parameter's value is text, a whole number, a decimal or a Boolean (sent as 1 or 0). Null values aren't sent.
 */
interface Analytics {
    fun log(event: String, vararg params: Pair<String, Any?>)

    fun screenViewed(screen: String)

    // The signed-in user the events are credited to, or null once signed out
    fun identify(userId: String?)
}
