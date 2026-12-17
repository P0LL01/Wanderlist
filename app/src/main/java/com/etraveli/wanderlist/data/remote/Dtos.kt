package com.etraveli.wanderlist.data.remote

import com.etraveli.wanderlist.model.Destination
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * DTO = Data Transfer Object: a class that mirrors the JSON exactly as the server sends it.
 * We convert it to our own clean model (Destination) straight away, so the rest of the app
 * never depends on how some server names its fields.
 */

@Serializable
data class CountryDto(
    val iso2Code: String,
    val name: String,
    val region: RegionDto,
    val capitalCity: String,
    // The World Bank sends coordinates as text, e.g. "59.3327"
    val longitude: String,
    val latitude: String,
)

@Serializable
data class RegionDto(val value: String)

/**
 * Returns null for entries we cannot use: the list also contains groups like
 * "World" or "Euro area" (region "Aggregates") and places without a capital or coordinates.
 */
fun CountryDto.toDestinationOrNull(): Destination? {
    val region = region.value.trim()
    val lat = latitude.toDoubleOrNull()
    val lon = longitude.toDoubleOrNull()
    if (region == "Aggregates" || capitalCity.isBlank() || lat == null || lon == null) return null
    return Destination(
        iso2 = iso2Code,
        name = name,
        capital = capitalCity,
        region = region,
        latitude = lat,
        longitude = lon,
    )
}

@Serializable
data class WeatherResponseDto(val current: CurrentWeatherDto)

@Serializable
data class CurrentWeatherDto(
    // @SerialName maps the JSON name to a Kotlin-style property name
    @SerialName("temperature_2m") val temperature: Double,
    @SerialName("weather_code") val weatherCode: Int,
)
