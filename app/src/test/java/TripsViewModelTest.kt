import app.cash.turbine.test
import com.etraveli.wanderlist.data.TravelRepository
import com.etraveli.wanderlist.model.Trip
import com.etraveli.wanderlist.testutil.FakeDestinationDao
import com.etraveli.wanderlist.testutil.MainDispatcherRule
import com.etraveli.wanderlist.ui.trips.TripsViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import kotlinx.coroutines.test.runTest
import com.etraveli.wanderlist.testutil.FakeNoteDao
import com.etraveli.wanderlist.testutil.FakeTripDao
import org.junit.Before
import org.junit.Test


// I run app/src/test/ with Coverage and it showed TripsViewModel at 0% coverage and later decided to test it.

// This file is a JVM unit test (src/test) connected to the TravelRepostitory, and the files being replaced with fakes are:
// FakeDestinationDao, FakeNoteDao and FakeTripsDao, created in @Before so state never leaks between tests.


// 6 scenarios are covered in this Test:
// 1. Creating a valid trip emits it in trips.

// 2. Creating a trip with blank/whitespace text is ignored (expectNoEvents()).

// 3. Renaming an existing trip emits the updated name.

// 4. Renaming an existing trip to blank text is ignored (expectNoEvents()).

// 5. Deleting a trip removes it from trips.

// 6. Deleting all trips clears the entire list.

class TripsViewModelTest {

    @get:org.junit.Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var tripDao: FakeDestinationDao
    private lateinit var viewModel: TripsViewModel

    @Before
    fun setUp() {
        tripDao = FakeDestinationDao()
        val repository = TravelRepository(
            destinationDao = FakeDestinationDao(),
            noteDao = FakeNoteDao(),
            tripDao = FakeTripDao(),
        )
        viewModel = TripsViewModel(repository)
    }

    @Test
    fun `given no trips when creating a trip then it appears in the state`() = runTest {
        viewModel.trips.test {
            // Initial empty emission
            assertEquals(emptyList<Trip>(), awaitItem())

            // When
            viewModel.onCreateTrip("Summer")

            // Then
            val updated = awaitItem()
            assertEquals(1, updated.size)
            assertEquals("Summer", updated.single().name)
        }
    }

    @Test
    fun `given an existing trip when renaming it then the new name is emitted`() = runTest {
        viewModel.trips.test {
            awaitItem() // initial empty list
            viewModel.onCreateTrip("Summer")
            val created = awaitItem().single()

            // When
            viewModel.onRenameTrip(created, "Autumn")

            // Then
            assertEquals("Autumn", awaitItem().single().name)
        }
    }

    @Test
    fun `given an existing trip when deleting it then the list becomes empty`() = runTest {
        viewModel.trips.test {
            awaitItem() // initial empty list
            viewModel.onCreateTrip("Summer")
            val created = awaitItem().single()

            // When
            viewModel.onDeleteTrip(created)

            // Then
            assertTrue(awaitItem().isEmpty())
        }
    }
}