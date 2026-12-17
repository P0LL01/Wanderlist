package com.etraveli.wanderlist.data.local

import android.database.sqlite.SQLiteConstraintException
import app.cash.turbine.test
import com.etraveli.wanderlist.model.Trip
import com.etraveli.wanderlist.model.sampleDestinations
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Tests the SQL and the relations of day 6 on a real (in-memory) database.
 * Every test starts with an empty database, so the tests cannot disturb each other.
 *
 * Names: `given_when_then` with underscores. A test that runs on a phone cannot have spaces in its
 * name (see the note in exercises/day7.md).
 */
class WanderlistDatabaseTest {

    @get:Rule
    val databaseRule = InMemoryDatabaseRule()

    private val db get() = databaseRule.database

    private val europe = RegionEntity("Europe & Central Asia")
    private val asia = RegionEntity("East Asia & Pacific")
    private val greece =
        DestinationEntity("GR", "Greece", "Athens", europe.name, Coordinates(37.98, 23.73))
    private val portugal =
        DestinationEntity("PT", "Portugal", "Lisbon", europe.name, Coordinates(38.72, -9.14))
    private val japan =
        DestinationEntity("JP", "Japan", "Tokyo", asia.name, Coordinates(35.68, 139.69))

    // Given, for every test: two regions and three destinations
    @Before
    fun fillTheDestinations() = runBlocking {
        db.destinationDao().saveAll(listOf(europe, asia), listOf(greece, portugal, japan))
    }

    // Destinations

    @Test
    fun givenThreeDestinations_whenGettingAll_thenTheyAreSortedByName() = runBlocking {
        // When
        val names = db.destinationDao().getAll().map { it.name }

        // Then
        assertEquals(listOf("Greece", "Japan", "Portugal"), names)
    }

    @Test
    fun givenPortugal_whenLoadingIt_thenTheCoordinatesComeBackFromTheEmbeddedColumns() =
        runBlocking<Unit> {
            // TODO 5a: Read the destinations back and check the Coordinates of Portugal (38.72, -9.14).   DONE✅DONE✅
            //
            // Given
            val dao = db.destinationDao()

            // When
            val destinations = dao.getAll()
            // Then
            val loadedPortugal = destinations.first{ it.iso2 == "PT" }
            assertEquals(Coordinates(38.72, -9.14), loadedPortugal.coordinates)
        }

    @Test
    fun givenANote_whenUpsertingTheDestinationAgain_thenItIsUpdatedAndTheNoteSurvives() =
        runBlocking<Unit> {
            // TODO 5a: Insert a note for GR. Upsert Greece again with another capital (greece.copy(capital = "Athina")).   DONE✅DONE✅
            // The capital changed AND the note is still there. Why would @Insert(onConflict = REPLACE) lose it?
            //
            // Given
            val dao = db.destinationDao()
            val noteDao = db.noteDao()
            noteDao.insert(NoteEntity(destinationIso2 = "GR", text = "foivos", updatedAt = 0L))

            // When
            dao.upsertDestinations(listOf(greece.copy(capital = "Athina")))
            val loadedGreece = dao.getAll().first { it.iso2 == "GR" }
            val loadedNote = noteDao.get("GR")

            // Then
            assertEquals("Athina", loadedGreece.capital)
            assertNotNull(loadedNote)
        }

    @Test(expected = SQLiteConstraintException::class)
    fun givenAnUnknownRegion_whenUpsertingADestination_thenItIsRefused() = runBlocking<Unit> {
        // TODO 5a: Foreign key: a destination whose region "Atlantis" is not in the regions table. The test expects SQLiteConstraintException.   DONE✅DONE✅
        //
        // Given
        val unknown = DestinationEntity("AT", "Atlantis", "Poseidonis", "Atlantis", Coordinates(0.0, 0.0))

        // When
        db.destinationDao().upsertDestinations(listOf(unknown))
    }

    // Notes (one-to-one)

    @Test
    fun givenANote_whenInsertedUpdatedAndDeleted_thenEachStepIsVisible() = runBlocking {
        // Given
        val dao = db.noteDao()

        // When + Then, three times
        dao.insert(NoteEntity("GR", "first", updatedAt = 1))
        assertEquals("first", dao.get("GR")?.text)

        dao.update(NoteEntity("GR", "second", updatedAt = 2))
        assertEquals("second", dao.get("GR")?.text)

        dao.delete(NoteEntity("GR", "second", updatedAt = 2))
        assertNull(dao.get("GR"))
    }

    @Test(expected = SQLiteConstraintException::class)
    fun givenANote_whenInsertingASecondOneForTheSameDestination_thenItIsRefused() =
        runBlocking<Unit> {
            // TODO 5b: Two inserts with the same destination_iso2 (the primary key). The second throws.   DONE✅DONE✅
            /// Given
            val dao = db.noteDao()
            dao.insert(NoteEntity("GR", "first", updatedAt = 1))

            // When
            dao.insert(NoteEntity("GR", "second", updatedAt = 2))
        }

    @Test(expected = SQLiteConstraintException::class)
    fun givenAnUnknownDestination_whenInsertingANoteForIt_thenItIsRefused() = runBlocking<Unit> {
        // TODO 5b: A note for the destination "XX" (not in the table): the foreign key refuses it.   DONE✅DONE✅
        //
        // Given
        // When
        db.noteDao().insert(NoteEntity("XX", "ghost", updatedAt = 1))
        // Then
    }

    @Test
    fun givenNoNote_whenOneIsInserted_thenObserveWithNoteEmitsAgain() = runBlocking<Unit> {
        // TODO 5b: Turbine on observeWithNote("GR"): the first item has no note. Insert one. The next item has it. DONE✅DONE✅
        // Nobody asks the database again: the Flow tells.
        db.destinationDao().observeWithNote("GR").test {
            // Given
            assertNull(awaitItem()?.note)

            // When
            db.noteDao().insert(NoteEntity("GR", "hello", updatedAt = 1))

            // Then
            assertEquals("hello", awaitItem()?.note?.text)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // Regions (one-to-many)

    @Test
    fun givenEurope_whenObservingTheRegion_thenItHasAllItsDestinations() = runBlocking<Unit> {
        // TODO 5c: observeRegion(europe.name).first(): Greece and Portugal are in it, Japan is not.  DONE✅DONE✅
        //
        val region = db.destinationDao().observeRegion(europe.name).first()

        // Then
        assertEquals(setOf("GR", "PT"), region?.destinations?.map { it.iso2 }?.toSet())
    }

    @Test
    fun givenARegionThatDoesNotExist_whenObservingIt_thenTheResultIsNull() = runBlocking<Unit> {
        // TODO 5c: A region that does not exist gives null, not an empty list.  DONE✅DONE✅
        //
        // Given
        // When
        val region = db.destinationDao().observeRegion("Atlantis").first()
        // Then
        assertNull(region)
    }

    // Trips (many-to-many)

    @Test
    fun givenTwoTrips_whenDestinationsAreAdded_thenEachSideSeesTheOther() = runBlocking<Unit> {
        // TODO 5d: Two trips, three pairs: Summer has GR and PT, Weekend has GR. Insert with tripDao.insert (it returns the id),   DONE✅DONE✅
        // addDestination for each pair, then read observeAll() and observeTripIdsWith("GR").
        //
        // Given
        val trips = db.tripDao()
        val summerId = trips.insert(TripEntity(name = "Summer", createdAt = 1))
        val weekendId = trips.insert(TripEntity(name = "Weekend", createdAt = 2))

        // When
        trips.addDestination(TripDestinationCrossRef(summerId, "GR"))
        trips.addDestination(TripDestinationCrossRef(summerId, "PT"))
        trips.addDestination(TripDestinationCrossRef(weekendId, "GR"))

        val allTrips = trips.observeAll().first()
        val tripIdsWithGreece = trips.observeTripIdsWith("GR").first()

        // Then
        val summer = allTrips.first { it.trip.id == summerId }
        val weekend = allTrips.first { it.trip.id == weekendId }
        assertEquals(setOf("GR", "PT"), summer.destinations.map { it.iso2 }.toSet())
        assertEquals(setOf("GR"), weekend.destinations.map { it.iso2 }.toSet())
        assertEquals(setOf(summerId, weekendId), tripIdsWithGreece.toSet())
    }

    @Test
    fun givenADestinationInATrip_whenAddingItAgain_thenTheSecondIsIgnored() = runBlocking<Unit> {
        // TODO 5d: addDestination twice with the same pair: OnConflictStrategy.IGNORE means no error and one row.   DONE✅DONE✅
        //
        // Given
        val trips = db.tripDao()
        val tripId = trips.insert(TripEntity(name = "Summer", createdAt = 1))
        trips.addDestination(TripDestinationCrossRef(tripId, "GR"))

        // When
        trips.addDestination(TripDestinationCrossRef(tripId, "GR"))

        // Then
        val destinations = trips.observeAll().first().single().destinations
        assertEquals(listOf("GR"), destinations.map { it.iso2 })
    }

    @Test
    fun givenATripWithADestination_whenDeletingTheTrip_thenOnlyThePairIsRemoved() =
        runBlocking<Unit> {
            // TODO 5d: Delete a trip that has a destination. The pairs are gone (CASCADE), the destinations are not.   DONE✅DONE✅
            //
            // Given
            val trips = db.tripDao()
            val tripId = trips.insert(TripEntity(name = "Summer", createdAt = 1))
            trips.addDestination(TripDestinationCrossRef(tripId, "GR"))

            // When
            trips.delete(TripEntity(id = tripId, name = "Summer", createdAt = 1L))

            // Then
            assertTrue(trips.observeTripIdsWith("GR").first().isEmpty())
            assertEquals(3, db.destinationDao().getAll().size)
        }

    @Test
    fun givenTwoTrips_whenDeletingAll_thenNoTripIsLeft() = runBlocking {
        // Given
        val trips = db.tripDao()
        trips.insert(TripEntity(name = "A", createdAt = 1))
        trips.insert(TripEntity(name = "B", createdAt = 2))

        // When
        trips.deleteAll()

        // Then
        assertTrue(trips.observeAll().first().isEmpty())
    }

    @Test
    fun givenAnOldAndANewTrip_whenListingThem_thenTheNewestComesFirst() = runBlocking<Unit> {
        // TODO 5d: Two trips with created_at 1 and 2: observeAll() lists the one with 2 first.  DONE✅DONE✅
        //
        // Given
        val trips = db.tripDao()
        trips.insert(TripEntity(name = "Old", createdAt = 1))
        trips.insert(TripEntity(name = "New", createdAt = 2))

        // When
        val names = trips.observeAll().first().map { it.trip.name }

        // Then
        assertEquals(listOf("New", "Old"), names)
    }
}
