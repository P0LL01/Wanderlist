package com.etraveli.wanderlist.data.remote

import com.etraveli.wanderlist.R
import com.etraveli.wanderlist.testutil.mockHttpClient
import com.etraveli.wanderlist.testutil.respondJson
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.request
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests the real WanderlistApi (requests, JSON, filtering) against a pretend server.
 * The test never uses the internet, so it is fast and gives the same result at 3 a.m. on a train.
 */
class WanderlistApiTest {

    // The answer of the World Bank has this shape: [ {paging info}, [ countries ] ]
    private val worldBankJson = """
        [
          {"page": 1, "pages": 1, "per_page": 300, "total": 3},
          [
            {"id": "JPN", "iso2Code": "JP", "name": "Japan", "region": {"id": "EAS", "value": "East Asia & Pacific"},
             "capitalCity": "Tokyo", "longitude": "139.77", "latitude": "35.67"},
            {"id": "WLD", "iso2Code": "1W", "name": "World", "region": {"id": "NA", "value": "Aggregates"},
             "capitalCity": "", "longitude": "", "latitude": ""},
            {"id": "GRC", "iso2Code": "GR", "name": "Greece", "region": {"id": "ECS", "value": "Europe & Central Asia"},
             "capitalCity": "Athens", "longitude": "23.7348", "latitude": "37.9755"}
          ]
        ]
    """.trimIndent()

    @Test
    fun `given the world bank json, when fetching destinations, then aggregates are dropped and the rest is sorted by name`() =
        runTest {
            // Given
            val api = WanderlistApi(mockHttpClient { respondJson(worldBankJson) })

            // When
            val destinations = api.fetchDestinations()

            // Then
            assertEquals(
                listOf("Greece", "Japan"),
                destinations.map { it.name }) // "World" is gone, G before J
            assertEquals("Athens", destinations.first().capital)
            assertEquals(37.9755, destinations.first().latitude, 0.0001)
        }

    @Test
    fun `given a pretend server, when fetching destinations, then it asks the world bank for json`() =
        runTest {
            // TODO 4a: The handler of mockHttpClient receives the request: save request.url.toString() in a variable  DONE✅DONE✅
            // and check it starts with "https://api.worldbank.org/v2/country" and contains "format=json".
            //
            // Given
            var capturedUrl: String? = null
            val api = WanderlistApi(
                mockHttpClient { request ->
                    capturedUrl = request.url.toString()
                    respondJson("""[{"page":1,"pages":1,"per_page":50,"total":0},[]]""")
                }
            )

            // When
            api.fetchDestinations()

            // Then
            val url = requireNotNull(capturedUrl)
            assertTrue(url, url.startsWith("https://api.worldbank.org/v2/country"))
            assertTrue(url, "format=json" in url)
        }

    @Test
    fun `given a weather answer, when fetching the weather, then the code becomes a text`() =
        runTest {
            // TODO 4a: Answer with {"current": {"temperature_2m": 21.4, "weather_code": 61}} and check temperatureCelsius  DONE✅DONE✅
            // and descriptionRes (code 61 = R.string.weather_rain). assertEquals on Double needs a delta (third parameter).
            //
            // Given
            val api = WanderlistApi(
                mockHttpClient {
                    respondJson("""{"current": {"temperature_2m": 21.4, "weather_code": 61}}""")                }
            )
            // When
            val weather = api.fetchWeather(37.98, 23.72)
            // Then
            assertEquals(21.4, weather.temperatureCelsius, 0.001)
            assertEquals(com.etraveli.wanderlist.R.string.weather_rain, weather.descriptionRes)
        }

    @Test(expected = ServerResponseException::class)
    fun `given a server error, when fetching destinations, then it throws`() = runTest {
        // TODO 4a: respondJson("{}", HttpStatusCode.InternalServerError). With expectSuccess = true the client throws ServerResponseException.  DONE✅DONE✅
        // @Test(expected = ...) passes when that exception is thrown: replace TODO() with the call.
        //
        // Given
        val api = WanderlistApi(
            mockHttpClient {
                respondJson("{}", HttpStatusCode.InternalServerError)
            }
        )
        // When
        api.fetchDestinations()
    }
}
