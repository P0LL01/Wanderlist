package com.etraveli.wanderlist.ui.list

import app.cash.turbine.test
import com.etraveli.wanderlist.R
import com.etraveli.wanderlist.data.local.FavouritesStore
import com.etraveli.wanderlist.model.sampleDestinations
import com.etraveli.wanderlist.testutil.FakeDestinationRepository
import com.etraveli.wanderlist.testutil.MainDispatcherRule
import com.etraveli.wanderlist.testutil.testDataStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.IOException

/**
 * A ViewModel test. The ViewModel is the real one; its two helpers are
 *  - a FAKE repository (instead of the internet and the database),
 *  - a real DataStore in a temporary file (instead of the one of the phone).
 * Nothing here needs a phone: the whole class runs in about a second.
 */
class DestinationsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val folder = TemporaryFolder()

    private val repository = FakeDestinationRepository(sampleDestinations)

    private fun TestScope.viewModel() = DestinationsViewModel(
        repository = repository,
        favouritesStore = FavouritesStore(testDataStore(backgroundScope, folder)),
    )

    // Loading

    @Test
    fun `given a working repository, when the screen starts, then the list is loaded`() = runTest {
        // Given: the fake answers with sampleDestinations

        // When
        val viewModel = viewModel()

        // Then
        val state = viewModel.state.value
        assertEquals(LoadState.Content, state.loadState)
        assertEquals(sampleDestinations, state.destinations)
    }

    @Test
    fun `given a slow answer, when the screen starts, then the state is loading until the answer arrives`() =
        runTest {
            // Given: getDestinations() waits until we say go
            repository.gate = CompletableDeferred()

            // When
            val viewModel = viewModel()

            // Then
            assertEquals(LoadState.Loading, viewModel.state.value.loadState)

            // When: the answer arrives
            repository.gate!!.complete(Unit)

            // Then
            assertEquals(LoadState.Content, viewModel.state.value.loadState)
        }

    @Test
    fun `given a failing repository, when the screen starts, then the state is an error`() =
        runTest {
            // TODO 3a: Set repository.failWith = IOException("No internet") BEFORE you create the ViewModel (it loads in init).  DONE✅DONE✅
            // Then the loadState must be LoadState.Error(R.string.error_loading_destinations).
            //
            // Given
            repository.failWith = IOException("No internet")
            // When
            val viewModel = viewModel()
            // Then
            assertEquals(
                LoadState.Error(R.string.error_loading_destinations),
                viewModel.state.value.loadState
            )
        }

    @Test
    fun `given a failed load, when the internet is back and retry is called, then it recovers`() =
        runTest {
            // TODO 3a: Fail first, then set repository.failWith = null ("the internet is back"), call viewModel.load()  DONE✅DONE✅
            // and check for Content. repository.callCount tells how many times the screen asked.
            //
            repository.failWith = IOException("No internet")
            val viewModel = viewModel()
            assertEquals(
                LoadState.Error(R.string.error_loading_destinations),
                viewModel.state.value.loadState
            )

            // When
            repository.failWith = null // ("the internet is back")
            viewModel.load()
            // Then
            assertEquals(LoadState.Content, viewModel.state.value.loadState)
            assertEquals(2, repository.callCount)
        }

    @Test
    fun `given a slow answer, when it arrives, then the state goes from loading to content`() =
        runTest {
            // TODO 3d: Turbine: viewModel.state.test { awaitItem() ... }. Use repository.gate (see the test above)  DONE✅DONE✅
            // to keep the load waiting, then complete it and await the next item.
            //
            // Given
            val gate = CompletableDeferred<Unit>()
            repository.gate = gate
            val viewModel = viewModel()
            // When
            viewModel.state.test {
                assertEquals(LoadState.Loading, awaitItem().loadState)

                gate.complete(Unit)

                assertEquals(LoadState.Content, awaitItem().loadState)
            }
            // Then
        }

    // Pull to refresh

    @Test
    fun `given a loaded list, when a refresh fails, then the list is kept and not the error screen`() =
        runTest {
            // TODO 3b: Load fine, THEN set failWith, call viewModel.refresh(). The screen must keep the list  DONE✅DONE✅
            // (Content, the same destinations) and isRefreshing must be false again. Not the error screen!
            //
            // Given
            val viewModel = viewModel()
            val initialDestinations = viewModel.state.value.destinations
            assertEquals(LoadState.Content, viewModel.state.value.loadState)

            // When
            repository.failWith = IOException("No internet")
            viewModel.refresh()
            // Then
            assertEquals(LoadState.Content, viewModel.state.value.loadState)
            assertEquals(initialDestinations, viewModel.state.value.destinations)
            assertEquals(false, viewModel.state.value.isRefreshing)
        }

    @Test
    fun `given a loaded list, when a refresh succeeds, then the new list is shown`() = runTest {
        // TODO 3b: Change repository.destinations to sampleDestinations.take(2), refresh, and check the new size.  DONE✅DONE✅
        //
        // Given
        val viewModel = viewModel()
        assertEquals(LoadState.Content, viewModel.state.value.loadState)
        // When
        repository.destinations = sampleDestinations.take(2)
        viewModel.refresh()
        // Then
        assertEquals(2, viewModel.state.value.destinations.size)
        assertEquals(false, viewModel.state.value.isRefreshing)
    }

    // Search and filter

    @Test
    fun `given a loaded list, when the query changes, then only the matches are visible`() =
        runTest {
            // TODO 3c: viewModel.onQueryChange("jap"), then check state.visibleDestinations.  DONE✅DONE✅
            //
            // Given
            val viewModel = viewModel()
            assertEquals(LoadState.Content, viewModel.state.value.loadState)

            // When
            viewModel.onQueryChange("jap")
            // Then
            assertEquals(
                sampleDestinations.filter { it.iso2 == "JP" },
                viewModel.state.value.visibleDestinations
            )
        }

    // Favourites

    @Test
    fun `given no favourites, when toggling one, then it is saved and shows in the state`() =
        runTest {
            // TODO 3c: The favourite goes to the DataStore and comes back as a Flow, so it is not there at once.  DONE✅DONE✅
            // Wait for it: viewModel.state.first { "GR" in it.favourites }
            //
            // Given
            val viewModel = viewModel()
            assertEquals(emptySet<String>(), viewModel.state.value.favourites)

            // When
            viewModel.onToggleFavourite("GR")
            // Then
            val updatedState = viewModel.state.first { "GR" in it.favourites }
            assertTrue("GR" in updatedState.favourites)
        }

    @Test
    fun `given a favourite, when toggling it again, then it is removed`() = runTest {
        // TODO 3c: Toggle, wait until it is in the state, toggle again, wait until it is gone: first { "GR" !in it.favourites }.  DONE✅DONE✅
        //
        // Given
        val viewModel = viewModel()
        viewModel.onToggleFavourite("GR")
        viewModel.state.first { "GR" in it.favourites }
        // When
        viewModel.onToggleFavourite("GR")
        // Then
        val updatedState = viewModel.state.first { "GR" !in it.favourites }
        assertFalse("GR" in updatedState.favourites)
    }

    @Test
    fun `given a destination, when toggling its favourite twice, then one event is sent each time with the name`() =
        runTest {
            // TODO 3d: viewModel.favouriteEvents.test { ... awaitItem() }. Expect FavouriteEvent.Added("Greece"), then toggle again  DONE✅DONE✅
            // (after the favourite arrived in the state) and expect FavouriteEvent.Removed("Greece").
            //
            // Given
            val viewModel = viewModel()
            // When
            // Then
            viewModel.favouriteEvents.test {
                viewModel.onToggleFavourite("GR")
                assertEquals(FavouriteEvent.Added("Greece"), awaitItem())

                viewModel.state.first{ "GR" in it.favourites }

                viewModel.onToggleFavourite("GR")
                assertEquals(FavouriteEvent.Removed("Greece"), awaitItem())
            }
        }

    // Surprise me

    @Test
    fun `given a loaded list, when asking for a surprise, then one is picked and dismiss closes it`() =
        runTest {
            // TODO 3e: surprise starts as null. onSurpriseMe() fills it with one of the sampleDestinations, onDismissSurprise() empties it.  DONE✅DONE✅
            //
            // Given
            val viewModel = viewModel()
            assertNull(viewModel.state.value.surprise)

            // When
            viewModel.onSurpriseMe()
            assertTrue(viewModel.state.value.surprise in sampleDestinations)

            viewModel.onDismissSurprise()
            // Then
            assertNull(viewModel.state.value.surprise)
        }

    @Test
    fun `given a filtered list, when asking for a surprise, then it only picks what is visible`() =
        runTest {
            // TODO 3e: The pick is random, so ONE run proves nothing. Filter to one country with onQueryChange("Japan"),  DONE✅DONE✅
            // call onSurpriseMe() in repeat(20) { } and check it is always JP.
            //
            // Given
            val viewModel = viewModel()
            viewModel.onQueryChange("Japan")
            // When
            // Then
            repeat(20){
                viewModel.onSurpriseMe()
                assertEquals("JP", viewModel.state.value.surprise?.iso2)
            }

        }

    @Test
    fun `given a surprise, when asking for another one, then it never repeats the current one`() =
        runTest {
            // TODO 3e: Call onSurpriseMe() many times. Before each call remember state.surprise; after it the new one must differ.  DONE✅DONE✅
            //
            // Given
            val viewModel = viewModel()
            viewModel.onSurpriseMe()
            // When

            repeat(20) {
                val previous = viewModel.state.value.surprise
                viewModel.onSurpriseMe()
                assertNotEquals(previous, viewModel.state.value.surprise)
            }
        }

    @Test
    fun `given nothing is visible, when asking for a surprise, then nothing is picked`() = runTest {
        // TODO 3e: onQueryChange("Atlantis"), onSurpriseMe(): surprise stays null.
        //
        // Given
        val viewModel = viewModel()
        viewModel.onQueryChange("Atlantis")

        // When
        viewModel.onSurpriseMe()
        // Then
        assertNull(viewModel.state.value.surprise)
    }
}
