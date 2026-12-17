package com.etraveli.wanderlist.data

import com.etraveli.wanderlist.data.local.DestinationsCache
import com.etraveli.wanderlist.data.remote.WanderlistApi
import com.etraveli.wanderlist.model.sampleDestinations
import com.etraveli.wanderlist.testutil.FakeDestinationDao
import com.etraveli.wanderlist.testutil.mockHttpClient
import com.etraveli.wanderlist.testutil.respondJson
import com.etraveli.wanderlist.testutil.testDataStore
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.IOException
import kotlin.time.Clock

/**
 * An integration test on your computer: the real repository, the real API code and the real cache,
 * with a fake at each edge (pretend internet, a map instead of the database).
 * It checks the rule of day 3: internet first, the saved list when the internet fails.
 */
class AppDestinationRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val worldBankJson = """
        [{"page": 1}, [
          {"iso2Code": "GR", "name": "Greece", "region": {"value": "Europe & Central Asia"},
           "capitalCity": "Athens", "longitude": "23.7348", "latitude": "37.9755"}
        ]]
    """.trimIndent()

    private var internetWorks = true

    private fun TestScope.repository(): AppDestinationRepository {
        val api = WanderlistApi(mockHttpClient {
            if (internetWorks) respondJson(worldBankJson) else throw IOException("No internet")
        })
        val cache = DestinationsCache(FakeDestinationDao(), testDataStore(backgroundScope, folder))
        return AppDestinationRepository(api, cache)
    }

    @Test
    fun `given internet, when getting the destinations, then it returns the fresh list`() =
        runTest {
            // Given
            val repository = repository()

            // When
            val destinations = repository.getDestinations()

            // Then
            assertEquals(listOf("GR"), destinations.map { it.iso2 })
        }

    @Test
    fun `given internet, when getting the destinations, then it saves the list and the time`() =
        runTest {
            // TODO 4b: Download once, then read repository.lastUpdated.first(): not null, and not before the start of the test.  DONE✅DONE✅
            //
            // Given
            val before = Clock.System.now().toEpochMilliseconds()
            val repository = repository()

            // When
            val destinations = repository.getDestinations()
            // Then
            assertTrue(destinations.isNotEmpty())
            val savedTime = requireNotNull(repository.lastUpdated.first())
            // assertNotNull(savedTime)
            assertTrue(savedTime >= before)
        }

    @Test
    fun `given a saved list and no internet, when getting the destinations, then it returns the saved list`() =
        runTest {
            // TODO 4b: Download while internetWorks = true (fills the cache), then set internetWorks = false and ask again.  DONE✅DONE✅
            //
            // Given
            val repository = repository()
            val cached = repository.getDestinations()
            internetWorks = false

            // When
            val result = repository.getDestinations()
            // Then

            assertEquals(cached, result)

        }

    @Test
    fun `given no internet and no saved list, when getting the destinations, then it throws`() =
        runTest {
            // TODO 4b: Offline from the start: nothing to fall back to. runCatching { ... }.exceptionOrNull() gives the error;  DONE✅DONE✅
            // check it is an IOException. This is what the ViewModel turns into the error screen.
            //
            // Given
            val repository = repository()
            internetWorks = false

            // When
            val error = runCatching { repository.getDestinations() }.exceptionOrNull()
            // Then
            assertTrue(error is IOException)
        }

    @Test
    fun `given a saved list and a server error, when getting the destinations, then it returns the saved list`() =
        runTest {
            // TODO 4b: Same as offline, but the server answers with an HTTP error: respondJson(json, HttpStatusCode.ServiceUnavailable).  DONE✅DONE✅
            // Tip: a `var status` that the handler reads lets you change the answer in the middle of the test.
            //
            // Given
            // Given
            var status = HttpStatusCode.OK
            val api = WanderlistApi(
                mockHttpClient {
                    respondJson(worldBankJson, status)
                }
            )
            val cache =
                DestinationsCache(FakeDestinationDao(), testDataStore(backgroundScope, folder))
            val repository = AppDestinationRepository(api, cache)

            val list = repository.getDestinations()
            status = HttpStatusCode.ServiceUnavailable

            // When
            val result = repository.getDestinations()

            // Then
            assertEquals(list, result)
        }

    @Test
    fun `given nothing was downloaded yet, when reading the saved time, then it is null`() =
        runTest {
            // TODO 4b: A new repository has never downloaded anything: lastUpdated.first() is null.  DONE✅DONE✅
            //
            // Given
            val repository = repository()
            // When
            val savedTime = repository.lastUpdated.first()
            // Then
            assertNull(savedTime)
        }
}
