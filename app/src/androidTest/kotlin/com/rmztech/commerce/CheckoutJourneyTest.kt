package com.rmztech.commerce

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

/** Run with a clean app data directory on an English-language emulator. */
class CheckoutJourneyTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun tap(text: String) {
        compose.waitUntil(8000) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().size == 1
        }
        compose.onNodeWithText(text).performClick()
    }

    @Test fun featuredProductToReceipt() {
        tap("Skip")
        tap("Shop now")
        tap("Add to bag")
        compose.waitUntil(8000) {
            compose.onAllNodesWithText("Add to bag  (1)").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription("Bag").performClick()
        tap("Checkout")
        tap("Continue")
        tap("Review order")
        tap("Place demo order")
        compose.waitUntil(8000) { compose.onAllNodesWithText("No payment was taken").fetchSemanticsNodes().isNotEmpty() }
        tap("Continue shopping")
        compose.onNodeWithText("Commerce").assertExists()
    }
}
