package com.etraveli.wanderlist.data

import com.etraveli.wanderlist.data.local.Coordinates
import com.etraveli.wanderlist.data.local.DestinationEntity
import com.etraveli.wanderlist.data.local.InMemoryDatabaseRule
import com.etraveli.wanderlist.data.local.RegionEntity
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
 * The repository on top of the real DAOs: it tests the decision "insert, update or delete?"
 * and the conversion to models, together with the database underneath (an integration test).
 *
 * Names: `given_when_then` with underscores. On a phone, a test name cannot contain spaces
 * (see the note in exercises/day7.md), so the backtick names of src/test are not possible here.
 */
class TravelRepositoryTest {

    @get:Rule
    val databaseRule = InMemoryDatabaseRule()

    private lateinit var repository: TravelRepository

    @Before
    fun setUp() = runBlocking {
        val db = databaseRule.database
        db.destinationDao().saveAll(
            listOf(RegionEntity("Europe")),
            listOf(DestinationEntity("GR", "Greece", "Athens", "Europe", Coordinates(37.98, 23.73))),
        )
        repository = TravelRepository(db.destinationDao(), db.noteDao(), db.tripDao())
    }

    @Test
    fun givenNoNote_whenSavingText_thenTheNoteIsCreatedAndTrimmed() = runBlocking<Unit> {
        // TODO 7: saveNote("GR", "  Plaka at night  "), then read observeNote("GR").first(): the text is trimmed and has a time.  DONE✅DONE✅
        //
        // Given
        repository.saveNote("GR", "  Plaka at night  ")
        val note = repository.observeNote("GR").first()
        // When

        // Then
        assertNotNull(note)
        assertEquals("Plaka at night", note?.text)
        assertTrue(note!!.updatedAtMillis!! > 0L)
    }

    @Test
    fun givenANote_whenSavingNewText_thenTheNoteIsChanged() = runBlocking<Unit> {
        // TODO 7: Two saves, the second text wins.  DONE✅DONE✅
        //
        // Given
        repository.saveNote("GR", "First note")

        // When
        repository.saveNote("GR", "Updated note")

        // Then
        assertEquals("Updated note", repository.observeNote("GR").first()?.text)
    }

    @Test
    fun givenANote_whenSavingBlankText_thenTheNoteIsDeleted() = runBlocking<Unit> {
        // TODO 7: A note, then saveNote with spaces only: the note is gone.  DONE✅DONE✅
        //
        // Given
        repository.saveNote("GR", "Plaka at night")

        // When
        repository.saveNote("GR", "   ")

        // Then
        assertNull(repository.observeNote("GR").first())
    }

    @Test
    fun givenNoNote_whenSavingBlankText_thenNothingHappens() = runBlocking<Unit> {
        // TODO 7: Blank text and no note yet: nothing happens, and nothing crashes.  DONE✅DONE✅
        //
        // Given
        // When
        repository.saveNote("GR", "   ")

        // Then
        assertNull(repository.observeNote("GR").first())
    }

    @Test
    fun givenATrip_whenRenamedAndThenDeleted_thenTheListFollowsEachStep() = runBlocking<Unit> {
        // TODO 7: createTrip, read repository.trips.first(), renameTrip, deleteTrip. Rename must keep createdAtMillis.  DONE✅DONE✅
        //
        // Given
        val tripId = repository.createTrip("Summer")
        val created = repository.trips.first().single()
        assertEquals("Summer", created.name)

        // When: rename
        repository.renameTrip(created, "Autumn")

        // Then: name updated and createdAtMillis preserved
        val renamed = repository.trips.first().single()
        assertEquals("Autumn", renamed.name)
        assertEquals(created.createdAtMillis, renamed.createdAtMillis)

        // When: delete
        repository.deleteTrip(created)

        // Then: trip is removed
        assertTrue(repository.trips.first().isEmpty())
    }

    @Test
    fun givenATrip_whenAddingAndThenRemovingADestination_thenTheTripFollows() = runBlocking<Unit> {
        // TODO 7: setInTrip(tripId, "GR", true) and then false. Check trips and observeTripIdsWith after each.  DONE✅DONE✅
        //
        // Given
        repository.createTrip("Summer")
        val tripId = repository.trips.first().single().id

        // When: add destination
        repository.setInTrip(tripId, "GR", true)

        // Then
        assertEquals(listOf("GR"), repository.trips.first().single().destinations.map { it.iso2 })
        assertEquals(setOf(tripId), repository.observeTripIdsWith("GR").first())

        // When: remove destination
        repository.setInTrip(tripId, "GR", false)

        // Then
        assertTrue(repository.trips.first().single().destinations.isEmpty())
        assertTrue(repository.observeTripIdsWith("GR").first().isEmpty())
    }
}
