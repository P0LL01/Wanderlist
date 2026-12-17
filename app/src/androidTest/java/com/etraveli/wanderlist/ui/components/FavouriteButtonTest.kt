package com.etraveli.wanderlist.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.etraveli.wanderlist.R
import com.etraveli.wanderlist.testutil.string
import com.etraveli.wanderlist.ui.theme.WanderlistTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * A Compose UI test. The rule starts a tiny Activity, and setContent shows ONE composable in it:
 * no navigation, no ViewModel, no internet. Then the test finds nodes on the screen and acts like a user.
 *
 * It works because FavouriteButton is stateless: it gets the state and reports clicks upwards.
 */
class FavouriteButtonTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun givenNotAFavourite_whenShown_thenItOffersToAddIt() {
        // Given + When
        composeRule.setContent { WanderlistTheme { FavouriteButton(isFavourite = false, onClick = {}) } }

        // Then: find by what a user (or a screen reader) perceives, not by an internal id
        composeRule.onNodeWithContentDescription(string(R.string.add_to_favourites)).assertIsDisplayed()
    }

    @Test
    fun givenAFavourite_whenShown_thenItOffersToRemoveIt() {
        // TODO 6a: Like the test above, with isFavourite = true and the other content description.   DONE✅DONE✅
        //
        // Given
        composeRule.setContent { WanderlistTheme { FavouriteButton(isFavourite = true, onClick = {}) } }

        // Then
        composeRule.onNodeWithContentDescription(string(R.string.remove_from_favourites)).assertIsDisplayed()
    }

    @Test
    fun givenTheButton_whenClicked_thenTheClickIsReportedUpwards() {
        // TODO 6a: Count the clicks in a variable, performClick() on the node, assertEquals(1, clicks).  DONE✅DONE✅
        //
        // Given
        var clicks = 0
        composeRule.setContent { WanderlistTheme { FavouriteButton(isFavourite = true, onClick = { clicks++ }) } }

        // When
        composeRule.onNodeWithContentDescription(string(R.string.remove_from_favourites)).performClick()

        // Then
        assertEquals(1, clicks)
    }
}
