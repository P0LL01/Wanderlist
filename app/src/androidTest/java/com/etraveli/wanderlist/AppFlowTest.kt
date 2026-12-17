package com.etraveli.wanderlist

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.etraveli.wanderlist.testutil.string
import org.junit.Rule
import org.junit.Test

/**
 * An end-to-end test: the REAL app (MainActivity, navigation, ViewModels, database, internet).
 * It is the most realistic test and the slowest, and the most fragile: it needs the internet
 * (or a saved list from an earlier run) and uses the data of the app on the phone.
 * So we write few of them, for the most important path, and only read, never change data.
 */
class AppFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun givenTheLoadedList_whenSearchingForGreeceAndOpeningIt_thenTheDetailsShowAndBackReturnsToTheList() {
        // TODO 8: 1. waitUntil the list is there (the internet is slow: never use Thread.sleep). 2. type "Greece" into the search field.  DONE✅DONE✅
        // 3. tap the card (careful: two nodes contain "Greece" now, find the card by its capital). 4. the detail shows "Capital: Athens".
        // 5. press back and check the list is shown again.
        //
        // Kept the Gemini comments because i was very very lost(sorry George<3)
        //
        // Given: wait for the real list to finish loading (never Thread.sleep)
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText(string(R.string.surprise_me), useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        // When: search for Greece, then tap the card by its capital ("Greece" now matches both the search field and the card)
        composeRule.onNodeWithText(string(R.string.search_destinations)).performTextInput("Greece")
        composeRule.onNodeWithText("Athens").performClick()

        // Then: the detail screen shows Athens, and pressing back returns to the list
        composeRule.onNodeWithText("Capital: Athens").assertIsDisplayed()

        composeRule.onNodeWithContentDescription(string(R.string.back)).performClick()
        composeRule.onNodeWithText("Athens").assertIsDisplayed()
    }
}
