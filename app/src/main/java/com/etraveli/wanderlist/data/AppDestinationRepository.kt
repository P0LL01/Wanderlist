package com.etraveli.wanderlist.data

import com.etraveli.wanderlist.data.local.DestinationsCache
import com.etraveli.wanderlist.data.remote.WanderlistApi
import com.etraveli.wanderlist.model.Destination
import com.etraveli.wanderlist.model.Weather
import kotlinx.coroutines.flow.Flow
import kotlin.coroutines.cancellation.CancellationException

/**
 * The single place that decides where data comes from: network or saved copy.
 * The screens never talk to the network or to storage directly.
 */

interface DestinationRepository {
    val lastUpdated: Flow<Long?>
    suspend fun getDestinations(): List<Destination>
    suspend fun getWeather(destination: Destination): Weather
}

class AppDestinationRepository(
    private val api: WanderlistApi,
    private val cache: DestinationsCache,
) : DestinationRepository {

    /** When the list was last downloaded (milliseconds), or null if it never was. */
    override val lastUpdated: Flow<Long?> = cache.savedAt

    override suspend fun getDestinations(): List<Destination> =
        try {
            val fresh = api.fetchDestinations()
            cache.write(fresh, System.currentTimeMillis()) // keep a copy, and the time, for when the internet is gone
            fresh
        } catch (e: CancellationException) {
            throw e // never swallow cancellation, coroutines rely on it
        } catch (e: Exception) {
            // No internet or server error: use the list saved last time, if there is one
            cache.read() ?: throw e
        }

    override suspend fun getWeather(destination: Destination): Weather =
        api.fetchWeather(destination.latitude, destination.longitude)
}
