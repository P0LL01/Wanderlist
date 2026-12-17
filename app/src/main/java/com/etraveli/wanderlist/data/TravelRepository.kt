package com.etraveli.wanderlist.data

import com.etraveli.wanderlist.data.local.DestinationDao
import com.etraveli.wanderlist.data.local.NoteDao
import com.etraveli.wanderlist.data.local.NoteEntity
import com.etraveli.wanderlist.data.local.TripDao
import com.etraveli.wanderlist.data.local.TripDestinationCrossRef
import com.etraveli.wanderlist.data.local.TripEntity
import com.etraveli.wanderlist.data.local.toDestination
import com.etraveli.wanderlist.data.local.toNote
import com.etraveli.wanderlist.data.local.toTrip
import com.etraveli.wanderlist.model.Destination
import com.etraveli.wanderlist.model.Note
import com.etraveli.wanderlist.model.Trip
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Your own travel data: notes and trips. Unlike the destinations, it is not on any server:
 * the database on this phone is the only copy.
 * The screens get models (Note, Trip, Destination), never entities.
 */
class TravelRepository(
    private val destinationDao: DestinationDao,
    private val noteDao: NoteDao,
    private val tripDao: TripDao,
) {

    // Notes (one-to-one)

    /** The note about this destination, again every time it changes. null = no note. */
    fun observeNote(iso2: String): Flow<Note?> =
        destinationDao.observeWithNote(iso2).map { it?.note?.toNote() }

    /** Insert, update or delete: which one depends on what is already in the table. */
    suspend fun saveNote(iso2: String, text: String) {
        val existing = noteDao.get(iso2)
        val now = System.currentTimeMillis()
        when {
            text.isBlank() -> if (existing != null) noteDao.delete(existing)
            existing == null -> noteDao.insert(NoteEntity(destinationIso2 = iso2, text = text.trim(), updatedAt = now))
            else -> noteDao.update(existing.copy(text = text.trim(), updatedAt = now))
        }
    }

    suspend fun deleteNote(iso2: String) {
        noteDao.get(iso2)?.let { noteDao.delete(it) }
    }

    // Regions (one-to-many)

    /** All destinations in this region, sorted by name. */
    fun observeRegion(region: String): Flow<List<Destination>> =
        destinationDao.observeRegion(region).map { regionWithDestinations ->
            regionWithDestinations?.destinations.orEmpty()
                .map { it.toDestination() }
                .sortedBy { it.name }
        }

    // Trips (many-to-many)

    /** Every trip with its destinations, again every time a trip or a destination of a trip changes. */
    val trips: Flow<List<Trip>> = tripDao.observeAll().map { trips -> trips.map { it.toTrip() } }

    /** The ids of the trips that contain this destination. */
    fun observeTripIdsWith(iso2: String): Flow<Set<Long>> =
        tripDao.observeTripIdsWith(iso2).map { it.toSet() }

    suspend fun createTrip(name: String) {
        tripDao.insert(TripEntity(name = name.trim(), createdAt = System.currentTimeMillis()))
    }

    suspend fun renameTrip(trip: Trip, newName: String) {
        // @Update finds the row by its primary key (id) and writes all the other columns
        tripDao.update(TripEntity(id = trip.id, name = newName.trim(), createdAt = trip.createdAtMillis))
    }

    suspend fun deleteTrip(trip: Trip) {
        // @Delete only looks at the primary key
        tripDao.delete(TripEntity(id = trip.id, name = trip.name, createdAt = trip.createdAtMillis))
    }

    suspend fun setInTrip(tripId: Long, iso2: String, inTrip: Boolean) {
        val crossRef = TripDestinationCrossRef(tripId = tripId, destinationIso2 = iso2)
        if (inTrip) tripDao.addDestination(crossRef) else tripDao.removeDestination(crossRef)
    }

    suspend fun deleteAllTrips() {
        tripDao.deleteAll()
    }
}
