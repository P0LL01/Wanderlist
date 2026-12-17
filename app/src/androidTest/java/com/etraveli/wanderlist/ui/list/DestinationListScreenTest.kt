package com.etraveli.wanderlist.ui.list

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.etraveli.wanderlist.R
import com.etraveli.wanderlist.model.sampleDestinations
import com.etraveli.wanderlist.testutil.string
import com.etraveli.wanderlist.ui.theme.WanderlistTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * The whole list screen, without ViewModel and navigation: the test is the "ViewModel".
 * It hands the screen a ListUiState and checks what is drawn. Because the screen only draws a state
 * and reports events, one test per state is cheap: loading, error, empty, content.
 */
class DestinationListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val content = ListUiState(loadState = LoadState.Content, destinations = sampleDestinations)

    private var retries = 0
    private var surprises = 0

    private fun show(state: ListUiState, onQueryChange: (String) -> Unit = {}) {
        composeRule.setContent {
            WanderlistTheme {
                DestinationListScreen(
                    state = state,
                    darkTheme = false,
                    onDarkThemeChange = {},
                    onQueryChange = onQueryChange,
                    onFavouritesOnlyChange = {},
                    onToggleFavourite = {},
                    onDestinationClick = {},
                    onRetry = { retries++ },
                    onRefresh = {},
                    onSurpriseMe = { surprises++ },
                    onDismissSurprise = {},
                    onTripsClick = {},
                )
            }
        }
    }

    @Test
    fun givenALoadedList_whenShown_thenTheDestinationsAndTheSurpriseButtonAreThere() {
        // Given + When
        show(content)

        // Then
        composeRule.onNodeWithText("Sweden").assertIsDisplayed()
        composeRule.onNodeWithText("Japan").assertIsDisplayed()
        // useUnmergedTree: the button joins its icon and text into one node; look at the text inside
        composeRule.onNodeWithText(string(R.string.surprise_me), useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun givenTheLoadingState_whenShown_thenThereAreNoDestinationsAndNoSurpriseButton() {
        // TODO 6c: ListUiState(loadState = LoadState.Loading). assertDoesNotExist() on a card and on the Surprise button  DONE✅DONE✅
        // (the button text needs useUnmergedTree = true, see the test above).
        //
        // Given
        // When
        show(ListUiState(loadState = LoadState.Loading))
        // Then
        composeRule.onNodeWithText("Greece").assertDoesNotExist()
        composeRule.onNodeWithText(string(R.string.surprise_me), useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun givenTheErrorState_whenRetryIsClicked_thenTheMessageWasShownAndOnRetryIsCalled() {
        // TODO 6c: LoadState.Error(R.string.error_loading_destinations): the message is shown, a click on Retry increases `retries`.  DONE✅DONE✅
        //
        // Given
        // When
        show(ListUiState(loadState = LoadState.Error(R.string.error_loading_destinations)))

        // Then
        composeRule.onNodeWithText(string(R.string.error_loading_destinations)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.retry)).performClick()
        assertEquals(1, retries)
    }

    @Test
    fun givenASearchWithoutResult_whenShown_thenItSaysSo() {
        // Given + When
        show(content.copy(query = "Atlantis"))

        // Then
        composeRule.onNodeWithText(string(R.string.no_destinations_found)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.surprise_me), useUnmergedTree = true).assertDoesNotExist() // nothing to pick from
    }

    @Test
    fun givenFavouritesOnlyWithoutFavourites_whenShown_thenTheHintIsThere() {
        // TODO 6c: content.copy(favouritesOnly = true) has no favourites: the "No favourites yet" text appears.  DONE✅DONE✅
        //
        // Given
        // When
        show(content.copy(favouritesOnly = true))
        // Then
        composeRule.onNodeWithText(string(R.string.no_favourites_yet)).assertIsDisplayed()
    }

    @Test
    fun givenALoadedList_whenSurpriseMeIsClicked_thenOnSurpriseMeIsCalled() {
        // TODO 6c: Click the Surprise me button (useUnmergedTree = true) and check `surprises`.  DONE✅DONE✅
        //
        // Given
        show(content)
        // When
        composeRule.onNodeWithText(string(R.string.surprise_me), useUnmergedTree = true).performClick()
        // Then
        assertEquals(1, surprises)
    }

    @Test
    fun givenASurprise_whenShown_thenTheDialogOpens() {
        // Given + When
        show(content.copy(surprise = sampleDestinations.first { it.iso2 == "PT" }))

        // Then
        composeRule.onNodeWithText(string(R.string.capital_label, "Lisbon")).assertIsDisplayed()
    }

    @Test
    fun givenAKnownUpdateTime_whenShown_thenTheTimeIsVisible() {
        // Given + When
        show(content.copy(lastUpdatedMillis = 1_795_529_100_000L))

        // Then: substring = true, because the text is "Updated <date>" and we only know the first word
        composeRule.onNodeWithText(string(R.string.last_updated, ""), substring = true).assertIsDisplayed()
    }

    @Test
    fun givenAnUnknownUpdateTime_whenShown_thenNoTimeIsVisible() {
        // Given + When
        show(content.copy(lastUpdatedMillis = null))

        // Then
        composeRule.onNodeWithText(string(R.string.last_updated, ""), substring = true).assertDoesNotExist()
    }

    /**
     * State hoisting at work: this test keeps the state itself and updates it when the screen reports
     * a new query, exactly like the real ViewModel does. Typing must filter the list.
     */
    @Test
    fun givenTheFullList_whenTypingInTheSearchField_thenTheListIsFiltered() {
        // TODO 6d: State hoisting: the test is the ViewModel. Keep the state in `remember { mutableStateOf(content) }` INSIDE setContent,  DONE✅DONE✅
        // and in onQueryChange do state = state.copy(query = it). Then performTextInput("Jap") on the search field and check
        // that Japan is shown and Sweden is gone.
        //
        // Given
        composeRule.setContent {
            WanderlistTheme {
                var state by remember { mutableStateOf(content) }
                DestinationListScreen(
                    state = state,
                    darkTheme = false,
                    onDarkThemeChange = {},
                    onQueryChange = { state = state.copy(query = it) },
                    onFavouritesOnlyChange = {},
                    onToggleFavourite = {},
                    onDestinationClick = {},
                    onRetry = {},
                    onRefresh = {},
                    onSurpriseMe = {},
                    onDismissSurprise = {},
                    onTripsClick = {},
                )
            }
        }

        // When
        composeRule.onNode(hasSetTextAction()).performTextInput("Jap")
        // Then
        composeRule.onNodeWithText("Japan").assertIsDisplayed()
        composeRule.onNodeWithText("Sweden").assertDoesNotExist()

    }
}
