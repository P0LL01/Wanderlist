package com.etraveli.wanderlist.testutil

import com.etraveli.wanderlist.data.local.TripDao
import com.etraveli.wanderlist.data.local.TripDestinationCrossRef
import com.etraveli.wanderlist.data.local.TripEntity
import com.etraveli.wanderlist.data.local.TripWithDestinations
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map


// This fake TripsDao simulated Room reactively.
// It stores trips in a MutableStateFlow<List<TripEntity>> so any change pushes a new emission through
// observeAll() -> TravelRepository -> TripsViewModel.trips

// Uses nextID++ to mimic SQLite auto-generated IDs and creates a new list on every write so StateFlow
// detects the change.
class FakeTripDao : TripDao {
    private var nextId = 1L
    private val trips = MutableStateFlow<List<TripEntity>>(emptyList())

    override fun observeAll(): Flow<List<TripWithDestinations>> =
        trips.map { list -> list.map { TripWithDestinations(it, emptyList()) } }

    override fun observeTripIdsWith(iso2: String): Flow<List<Long>> = flowOf(emptyList())

    override suspend fun insert(trip: TripEntity): Long {
        val id = if (trip.id == 0L) nextId++ else trip.id
        trips.value = listOf(trip.copy(id = id)) + trips.value
        return id
    }

    override suspend fun update(trip: TripEntity) {
        trips.value = trips.value.map { if (it.id == trip.id) trip else it }
    }

    override suspend fun delete(trip: TripEntity) {
        trips.value = trips.value.filterNot { it.id == trip.id }
    }

    override suspend fun addDestination(crossRef: TripDestinationCrossRef) = Unit

    override suspend fun removeDestination(crossRef: TripDestinationCrossRef) = Unit

    override suspend fun deleteAll() {
        trips.value = emptyList()
    }
}