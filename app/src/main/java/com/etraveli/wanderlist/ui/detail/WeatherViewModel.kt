package com.etraveli.wanderlist.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
//import com.etraveli.wanderlist.data.AppDestinationRepository
import com.etraveli.wanderlist.model.Destination
import com.etraveli.wanderlist.model.Weather
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import com.etraveli.wanderlist.data.DestinationRepository

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val weather: Weather) : WeatherUiState
    data object Error : WeatherUiState
}

class WeatherViewModel(
    private val repository: DestinationRepository,
    private val destination: Destination,
) : ViewModel() {

    private val _state = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val state: StateFlow<WeatherUiState> = _state.asStateFlow()

    init {
        load()
    }

    // Loads the weather from the API repo, catches the errors when it fails.
    fun load() {
        _state.value = WeatherUiState.Loading
        viewModelScope.launch {
            _state.value = try {
                WeatherUiState.Success(repository.getWeather(destination))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                WeatherUiState.Error
            }
        }
    }

    companion object {
        fun factory(repository: DestinationRepository, destination: Destination) = viewModelFactory {
            initializer { WeatherViewModel(repository, destination) }
        }
    }
}
