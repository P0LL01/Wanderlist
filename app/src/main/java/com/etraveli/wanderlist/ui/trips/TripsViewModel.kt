package com.etraveli.wanderlist.ui.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.etraveli.wanderlist.WanderlistApplication
import com.etraveli.wanderlist.data.TravelRepository
import com.etraveli.wanderlist.model.Trip
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The "My trips" screen. The list comes straight from a Flow of the database:
 * create, rename or delete a trip, and the Flow emits the new list by itself.
 */
class TripsViewModel(private val repository: TravelRepository) : ViewModel() {

    /**
     * stateIn turns the Flow into a StateFlow (it always has a value) that the screen can collect.
     * WhileSubscribed(5_000): stop reading the database 5 seconds after the screen is gone
     * (not at once, so a rotation does not restart the query).
     */
    val trips: StateFlow<List<Trip>> = repository.trips.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun onCreateTrip(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.createTrip(name) }
    }

    fun onRenameTrip(trip: Trip, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch { repository.renameTrip(trip, newName) }
    }

    fun onDeleteTrip(trip: Trip) {
        viewModelScope.launch { repository.deleteTrip(trip) }
    }

    fun onDeleteAllTrips() {
        viewModelScope.launch { repository.deleteAllTrips() }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as WanderlistApplication).container
                TripsViewModel(container.travelRepository)
            }
        }
    }
}
