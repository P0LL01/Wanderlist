package com.etraveli.wanderlist.ui.list

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.etraveli.wanderlist.R
import com.etraveli.wanderlist.model.sampleDestinations
import com.etraveli.wanderlist.testutil.string
import com.etraveli.wanderlist.ui.theme.WanderlistTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SurpriseDialogTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val calls = mutableListOf<String>() // which buttons were pressed, in order

    @Test
    fun givenTheDialogForJapan_whenEachButtonIsClicked_thenEachCallsItsOwnFunction() {
        // Given
        composeRule.setContent {
            WanderlistTheme {
                SurpriseDialog(
                    destination = sampleDestinations.first { it.iso2 == "JP" },
                    onOpenDetails = { calls += "open" },
                    onAnotherOne = { calls += "another" },
                    onDismiss = { calls += "close" },
                )
            }
        }

        // Then: the destination is shown
        composeRule.onNodeWithText("Japan").assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.capital_label, "Tokyo")).assertIsDisplayed()

        // When
        composeRule.onNodeWithText(string(R.string.open_details)).performClick()
        composeRule.onNodeWithText(string(R.string.another_one)).performClick()
        composeRule.onNodeWithText(string(R.string.close)).performClick()

        // Then
        assertEquals(listOf("open", "another", "close"), calls)
    }
}
