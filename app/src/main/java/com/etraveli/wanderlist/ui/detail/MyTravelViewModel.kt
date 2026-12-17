package com.etraveli.wanderlist.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.etraveli.wanderlist.data.TravelRepository
import com.etraveli.wanderlist.model.Destination
import com.etraveli.wanderlist.model.Note
import com.etraveli.wanderlist.model.Trip
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Your own data about one destination, from the database. */
data class MyTravelUiState(
    val note: Note? = null,
    /** The other destinations in the same region. */
    val sameRegion: List<Destination> = emptyList(),
    /** All your trips, for the "Add to trip" dialog. */
    val trips: List<Trip> = emptyList(),
    /** The ids of the trips this destination is in. */
    val tripIds: Set<Long> = emptySet(),
)

/**
 * The "My travel" part of the detail screen. It only collects Flows from the repository:
 * when you save a note, the database changes, the Flow emits again, and the screen follows.
 * Nobody updates the state by hand after a save.
 */
class MyTravelViewModel(
    private val repository: TravelRepository,
    private val destination: Destination,
) : ViewModel() {

    private val _state = MutableStateFlow(MyTravelUiState())
    val state: StateFlow<MyTravelUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeNote(destination.iso2).collect { note ->
                _state.update { it.copy(note = note) }
            }
        }
        viewModelScope.launch {
            repository.observeRegion(destination.region).collect { destinations ->
                _state.update { it.copy(sameRegion = destinations.filter { d -> d.iso2 != destination.iso2 }) }
            }
        }
        viewModelScope.launch {
            repository.trips.collect { trips ->
                _state.update { it.copy(trips = trips) }
            }
        }
        viewModelScope.launch {
            repository.observeTripIdsWith(destination.iso2).collect { ids ->
                _state.update { it.copy(tripIds = ids) }
            }
        }
    }

    fun onSaveNote(text: String) {
        viewModelScope.launch { repository.saveNote(destination.iso2, text) }
    }

    fun onDeleteNote() {
        viewModelScope.launch { repository.deleteNote(destination.iso2) }
    }

    fun onInTripChange(tripId: Long, inTrip: Boolean) {
        viewModelScope.launch { repository.setInTrip(tripId, destination.iso2, inTrip) }
    }

    companion object {
        fun factory(repository: TravelRepository, destination: Destination) = viewModelFactory {
            initializer { MyTravelViewModel(repository, destination) }
        }
    }
}
