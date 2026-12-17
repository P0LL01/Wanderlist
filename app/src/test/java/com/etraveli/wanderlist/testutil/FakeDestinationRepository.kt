package com.etraveli.wanderlist.testutil

import com.etraveli.wanderlist.R
import com.etraveli.wanderlist.data.DestinationRepository
import com.etraveli.wanderlist.model.Destination
import com.etraveli.wanderlist.model.Weather
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow

class FakeDestinationRepository(var destinations: List<Destination> = emptyList()) :
    DestinationRepository {
    var failWith: Exception? = null

    // TODO: gate, callCount, weather, lastUpdated
    var gate: CompletableDeferred<Unit>? = null
    var callCount: Int = 0
        private set

    var weather: Weather = Weather(
        temperatureCelsius = 21.4,
        descriptionRes = R.string.weather_clear_sky,
    )
    override var lastUpdated = MutableStateFlow<Long?>(null)

    override suspend fun getDestinations(): List<Destination> {
        // TODO: count, wait for the gate, throw failWith, return destinations
        callCount++
        gate?.await()
        failWith?.let { throw it}
        return destinations
    }

    // TODO: getWeather
    override suspend fun getWeather(destination: Destination): Weather {
        failWith?.let { throw it }
        return weather
    }
}