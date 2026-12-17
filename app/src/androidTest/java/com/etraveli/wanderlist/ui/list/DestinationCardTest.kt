package com.etraveli.wanderlist.ui.list

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.etraveli.wanderlist.R
import com.etraveli.wanderlist.model.sampleDestinations
import com.etraveli.wanderlist.testutil.string
import com.etraveli.wanderlist.ui.theme.WanderlistTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DestinationCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val greece = sampleDestinations.first { it.iso2 == "GR" }

    private var cardClicks = 0
    private var heartClicks = 0

    private fun showCard(isFavourite: Boolean = false) {
        composeRule.setContent {
            WanderlistTheme {
                DestinationCard(
                    destination = greece,
                    isFavourite = isFavourite,
                    onClick = { cardClicks++ },
                    onToggleFavourite = { heartClicks++ },
                )
            }
        }
    }

    @Test
    fun givenGreece_whenTheCardIsShown_thenNameCapitalAndRegionAreThere() {
        // Given + When
        showCard()

        // Then
        composeRule.onNodeWithText("Greece").assertIsDisplayed()
        composeRule.onNodeWithText("Athens").assertIsDisplayed()
        composeRule.onNodeWithText("Europe & Central Asia").assertIsDisplayed()
    }

    @Test
    fun givenTheCard_whenTappingIt_thenItOpensWithoutTouchingTheHeart() {
        // TODO 6b: Click the text "Greece". The card click counter is 1 and the heart counter is 0.  DONE✅DONE✅
        //
        // Given
         showCard()
        // When
        composeRule.onNodeWithText("Greece").performClick()
        // Then
        assertEquals(1, cardClicks)
        assertEquals(0, heartClicks)
    }

    @Test
    fun givenTheCard_whenTappingTheHeart_thenTheFavouriteTogglesWithoutOpeningTheCard() {
        // TODO 6b: Click the heart (find it by its content description). The reverse of the test above.  DONE✅DONE✅
        //
        // Given
        showCard()
        // When
        composeRule.onNodeWithContentDescription(string(R.string.add_to_favourites)).performClick()
        // Then
        assertEquals(0, cardClicks)
        assertEquals(1, heartClicks)
    }

    @Test
    fun givenAFavourite_whenTheCardIsShown_thenItShowsTheRemoveHeart() {
        // TODO 6b: showCard(isFavourite = true), then look for the "Remove from favourites" description.  DONE✅DONE✅
        //
        // Given
        showCard(isFavourite = true)
        // When
        // Then
        composeRule.onNodeWithContentDescription(string(R.string.remove_from_favourites)).assertIsDisplayed()
    }
}
