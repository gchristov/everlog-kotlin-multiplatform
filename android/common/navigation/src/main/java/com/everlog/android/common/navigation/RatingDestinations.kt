package com.everlog.android.common.navigation

/**
 * Asks for a rating after something the user just did that qualifies, after [delayMillis], when the rating prompt's
 * pacing allows it. [source] names what asked in analytics, and [actionId] identifies this action, so it only counts
 * once if it's asked again, e.g. when the screen is recreated.
 */
data class RatePrompt(val source: String, val actionId: String, val delayMillis: Long) : CommonDestination
