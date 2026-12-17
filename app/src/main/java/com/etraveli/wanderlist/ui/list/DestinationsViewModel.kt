package com.etraveli.wanderlist.ui.list

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.etraveli.wanderlist.R
import com.etraveli.wanderlist.WanderlistApplication
import com.etraveli.wanderlist.data.DestinationRepository
import com.etraveli.wanderlist.data.local.FavouritesStore
import com.etraveli.wanderlist.model.Destination
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

/** A sealed interface lists ALL possible cases, so `when` can check we handled each one. */
sealed interface LoadState {
    data object Loading : LoadState
    data class Error(@param:StringRes val messageRes: Int) : LoadState
    data object Content : LoadState
}

/** Something that happened once and is shown once (as a toast), unlike state. */
sealed interface FavouriteEvent {
    data class Added(val name: String) : FavouriteEvent
    data class Removed(val name: String) : FavouriteEvent
}

/** Everything the list screen needs to draw itself. One immutable object = one source of truth. */
data class ListUiState(
    val loadState: LoadState = LoadState.Loading,
    val destinations: List<Destination> = emptyList(),
    val query: String = "",
    val favouritesOnly: Boolean = false,
    val favourites: Set<String> = emptySet(),
    /** When the list was last downloaded, in milliseconds. null = never (or not known). */
    val lastUpdatedMillis: Long? = null,
    /** The destination shown in the "Surprise me" dialog. null = no dialog. */
    val surprise: Destination? = null,
    val nextSurprise: Destination?= null,
    /** True while a pull-to-refresh is running. The list stays visible, unlike Loading. */
    val isRefreshing: Boolean = false,
) {
    /** Derived data: computed from the fields above, never stored separately. */
    val visibleDestinations: List<Destination>
        get() = destinations
            .filter { it.name.contains(query.trim(), ignoreCase = true) }
            .filter { !favouritesOnly || it.iso2 in favourites }
            // Sorts favourited destinations to the top of the list, then alphabetically
            .sortedWith(compareByDescending<Destination> { it.iso2 in favourites }.thenBy { it.name })
}

class DestinationsViewModel(
    private val repository: DestinationRepository,
    private val favouritesStore: FavouritesStore,
) : ViewModel() {

    private val _state = MutableStateFlow(ListUiState())
    val state: StateFlow<ListUiState> = _state.asStateFlow()

    // One-time events (show a toast once), unlike state. A Channel delivers each value only once.
    private val _favouriteEvents = Channel<FavouriteEvent>(Channel.BUFFERED)
    /** Emits an event right after a destination was added to or removed from the favourites. */
    val favouriteEvents: Flow<FavouriteEvent> = _favouriteEvents.receiveAsFlow()

    init {
        // Keep the screen in sync with the favourites saved on disk
        viewModelScope.launch {
            favouritesStore.favourites.collect { saved ->
                _state.update { it.copy(favourites = saved) }
            }
        }
        // Same pattern for the time of the last download
        viewModelScope.launch {
            repository.lastUpdated.collect { millis ->
                _state.update { it.copy(lastUpdatedMillis = millis) }
            }
        }
        load()
    }

    fun load() {
        _state.update { it.copy(loadState = LoadState.Loading) }
        viewModelScope.launch {
            try {
                val destinations = repository.getDestinations()
                _state.update { it.copy(loadState = LoadState.Content, destinations = destinations) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(loadState = LoadState.Error(R.string.error_loading_destinations)) }
            }
        }
    }

    /** Pull-to-refresh: load again, but keep showing the list while it loads. */
    fun refresh() {
        _state.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            try {
                val destinations = repository.getDestinations()
                _state.update { it.copy(loadState = LoadState.Content, destinations = destinations) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Nothing new and nothing saved: keep what is on the screen
            } finally {
                _state.update { it.copy(isRefreshing = false) }
            }
        }
    }
    // Replace onSurpriseMe() and onDismissSurprise() in DestinationsViewModel:
    fun onSurpriseMe() {
        _state.update { current ->
            val visible = current.visibleDestinations
            if (visible.isEmpty()) {
                current.copy(surprise = null, nextSurprise = null)
            } else {
                val chosen = current.nextSurprise?.takeIf { next -> visible.any { it.iso2 == next.iso2 } }
                    ?: visible.filter { it.iso2 != current.surprise?.iso2 }.randomOrNull()
                    ?: visible.random()
                val upcoming = visible.filter { it.iso2 != chosen.iso2 }.randomOrNull() ?: chosen
                current.copy(surprise = chosen, nextSurprise = upcoming)
            }
        }
    }

    fun onDismissSurprise() {
        _state.update { it.copy(surprise = null, nextSurprise = null) }
    }

    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query) }
    }

    fun onFavouritesOnlyChange(favouritesOnly: Boolean) {
        _state.update { it.copy(favouritesOnly = favouritesOnly) }
    }

    fun onToggleFavourite(iso2: String) {
        // Read the state BEFORE toggling: afterwards the favourites have already changed
        val current = _state.value
        val isAdding = iso2 !in current.favourites
        val name = current.destinations.firstOrNull { it.iso2 == iso2 }?.name ?: iso2
        viewModelScope.launch {
            favouritesStore.toggle(iso2)
            _favouriteEvents.send(if (isAdding) FavouriteEvent.Added(name) else FavouriteEvent.Removed(name))
        }
    }

    companion object {
        /** Tells Android how to build our ViewModel, because its constructor has parameters. */
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as WanderlistApplication).container
                DestinationsViewModel(container.repository, container.favouritesStore)
            }
        }
    }
}