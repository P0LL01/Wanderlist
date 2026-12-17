package com.etraveli.wanderlist.data.local

import com.etraveli.wanderlist.model.sampleDestinations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The functions between the tables and the models. No database needed to test them. */
class EntityMappingTest {

    @Test
    fun `given a destination, when it goes to the table and back, then it is unchanged`() {
        for (destination in sampleDestinations) {
            // Given: destination
            // When
            val roundTrip = destination.toEntity().toDestination()

            // Then
            assertEquals(destination, roundTrip)
        }
    }

    @Test
    fun `given a destination, when converting it to an entity, then latitude and longitude are embedded`() {
        // Given
        val portugal = sampleDestinations.first { it.iso2 == "PT" }

        // When
        val entity = portugal.toEntity()

        // Then
        assertEquals(Coordinates(38.72, -9.14), entity.coordinates)
    }

    @Test
    fun `given a note from before the migration, when converting it, then it has no edited date`() {
        // Given: updated_at = 0 means "not known"
        val entity = NoteEntity("GR", "Old note", updatedAt = 0)

        // When
        val note = entity.toNote()

        // Then
        assertNull(note.updatedAtMillis)
    }

    @Test
    fun `given a note with a time, when converting it, then text and time are kept`() {
        // Given
        val entity = NoteEntity("GR", "New note", updatedAt = 1_795_529_100_000L)

        // When
        val note = entity.toNote()

        // Then
        assertEquals("New note", note.text)
        assertEquals(1_795_529_100_000L, note.updatedAtMillis)
    }
}
