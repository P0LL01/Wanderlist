package com.etraveli.wanderlist.data.remote

import com.etraveli.wanderlist.model.Destination
import com.etraveli.wanderlist.model.Weather
import com.etraveli.wanderlist.model.weatherCondition
import com.etraveli.wanderlist.model.weatherDescription
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray

/** One shared JSON configuration. ignoreUnknownKeys: skip JSON fields we did not declare. */
val AppJson = Json { ignoreUnknownKeys = true }

fun createHttpClient(): HttpClient = HttpClient(OkHttp) {
    expectSuccess = true // turn HTTP 4xx/5xx answers into exceptions
    install(ContentNegotiation) { json(AppJson) }
    install(HttpTimeout) {
        requestTimeoutMillis = 15_000
    }
}

/** The two web services we use. Both are free and need no API key. */
class WanderlistApi(private val client: HttpClient) {

    suspend fun fetchDestinations(): List<Destination> {
        // The World Bank answers with a JSON array: [ {paging info}, [ ...countries... ] ]
        val response: JsonArray = client.get("https://api.worldbank.org/v2/country") {
            parameter("format", "json")
            parameter("per_page", 300)
        }.body()

        val countries = AppJson.decodeFromJsonElement(
            ListSerializer(CountryDto.serializer()),
            response[1],
        )
        return countries
            .mapNotNull { it.toDestinationOrNull() }
            .sortedBy { it.name }
    }

    suspend fun fetchWeather(latitude: Double, longitude: Double): Weather {
        val response: WeatherResponseDto = client.get("https://api.open-meteo.com/v1/forecast") {
            parameter("latitude", latitude)
            parameter("longitude", longitude)
            parameter("current", "temperature_2m,weather_code")
        }.body()

        return Weather(
            temperatureCelsius = response.current.temperature,
            descriptionRes = weatherDescription(response.current.weatherCode),
            condition = weatherCondition(response.current.weatherCode),
        )
    }
}