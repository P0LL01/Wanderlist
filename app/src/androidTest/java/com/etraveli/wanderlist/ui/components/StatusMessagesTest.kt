package com.etraveli.wanderlist.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.etraveli.wanderlist.R
import com.etraveli.wanderlist.testutil.string
import com.etraveli.wanderlist.ui.theme.WanderlistTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class StatusMessagesTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun givenAnError_whenShown_thenTheMessageAndARetryButtonAreThere() {
        // Given + When
        composeRule.setContent { WanderlistTheme { ErrorMessage(message = "Boom", onRetry = {}) } }

        // Then
        composeRule.onNodeWithText("Boom").assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.retry)).assertIsDisplayed()
    }

    @Test
    fun givenAnError_whenRetryIsClicked_thenOnRetryIsCalled() {
        // Given
        var retries = 0
        composeRule.setContent { WanderlistTheme { ErrorMessage(message = "Boom", onRetry = { retries++ }) } }

        // When
        composeRule.onNodeWithText(string(R.string.retry)).performClick()

        // Then
        assertEquals(1, retries)
    }

    @Test
    fun givenAnEmptyMessage_whenShown_thenItsTextIsThere() {
        // Given + When
        composeRule.setContent { WanderlistTheme { EmptyMessage(string(R.string.no_destinations_found)) } }

        // Then
        composeRule.onNodeWithText(string(R.string.no_destinations_found)).assertIsDisplayed()
    }
}
