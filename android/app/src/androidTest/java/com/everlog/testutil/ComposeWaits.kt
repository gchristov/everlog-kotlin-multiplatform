package com.everlog.testutil

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.ComposeTestRule

/**
 * Whether a node matching [matcher] shows, for waitUntil. Screens the tests open through the real app come and go on
 * their own: while one hands over to the next there's briefly no Compose screen to look in, and a screen that has just
 * launched can still be in its first layout. Both count as not there yet; any other error still fails the test.
 */
fun ComposeTestRule.exists(matcher: SemanticsMatcher): Boolean = try {
    onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
} catch (e: IllegalStateException) {
    if (e.message?.startsWith("No compose hierarchies found") != true) throw e
    false
} catch (e: IllegalArgumentException) {
    if (e.message?.startsWith("performMeasureAndLayout called during measure layout") != true) throw e
    false
}
