package com.rmztech.commerce

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

/** Run the Compose checkout on a local JVM using Robolectric. */
@org.junit.runner.RunWith(org.robolectric.RobolectricTestRunner::class)
@org.robolectric.annotation.Config(sdk = [35], qualifiers = "en-rUS-w411dp-h850dp")
class LocalJourneyTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun tap(text: String) {
        compose.waitUntil(8000) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().size == 1
        }
        compose.onNodeWithText(text).performClick()
    }

    @Test fun featuredProductToReceipt() {
        tap("Skip")
        tap("Search")
        compose.onNode(hasSetTextAction()).performTextInput("Sage")
        compose.waitUntil(12000) {
            compose.onAllNodesWithContentDescription("Save Sage Headphones").fetchSemanticsNodes().size == 1
        }
        compose.onNodeWithContentDescription("Save Sage Headphones").performClick()
        tap("Saved")
        tap("Sage Headphones")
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
