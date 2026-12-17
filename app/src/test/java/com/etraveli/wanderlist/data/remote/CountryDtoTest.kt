package com.etraveli.wanderlist.data.remote

import com.etraveli.wanderlist.model.Destination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

/** The World Bank list also has groups ("World") and places without a capital. We must drop them. */
class CountryDtoTest {

    // A helper with default values: every test only writes what it is about
    private fun dto(
        region: String = "Europe & Central Asia",
        capital: String = "Athens",
        latitude: String = "37.9755",
        longitude: String = "23.7348",
    ) = CountryDto(
        iso2Code = "GR",
        name = "Greece",
        region = RegionDto(region),
        capitalCity = capital,
        latitude = latitude,
        longitude = longitude,
    )

    @Test
    fun `given a normal country, when converting it, then it becomes a destination`() {
        // Given
        val country = dto()

        // When
        val destination = country.toDestinationOrNull()

        // Then
        assertEquals(Destination("GR", "Greece", "Athens", "Europe & Central Asia", 37.9755, 23.7348), destination)
    }

    @Test
    fun `given an aggregate, when converting it, then it is dropped`() {
        // TODO 2a: The region "Aggregates" (the World, the Euro area ...) is not a country: the result must be null.  DONE✅DONE✅
        // Build the input with dto(region = "Aggregates"), call toDestinationOrNull(), assertNull(...).
        //
        // Given
        val input = dto(region = "Aggregates")
        // When
        val destination = input.toDestinationOrNull()
        // Then
        assertNull(destination)
    }

    @Test
    fun `given a blank capital, when converting it, then it is dropped`() {
        // TODO 2a: A capital of only spaces is not a capital: the result must be null.  DONE✅DONE✅
        //
        // Given
        val countryDto = dto(capital = "   ")
        // When
        val destination = countryDto.toDestinationOrNull()
        // Then
        assertNull(destination)
    }

    @Test
    fun `given coordinates that are not numbers, when converting them, then the country is dropped`() {
        // TODO 2a: "" and "north" are not numbers. Two asserts in one test are fine when they check the same rule.  DONE✅DONE✅
        //
        // Given
        val emptyLatitude = dto(latitude = "")
        val nonNumericLongitude = dto(longitude = "north")
        // When
        val destinationLatitude = emptyLatitude.toDestinationOrNull()
        val destinationLongitude = nonNumericLongitude.toDestinationOrNull()
        // Then
        assertNull(destinationLongitude)
        assertNull(destinationLatitude)
    }

    @Test
    fun `given a region with spaces around it, when converting it, then the region is trimmed`() {
        // TODO 2a: " South Asia " must become "South Asia". Use ?.region on the result: it is nullable.  DONE✅DONE✅
        //
        // Given
        val nonTrimedRegion = dto(region = " South Asia ")
        // When
        val trimedRegion = nonTrimedRegion.toDestinationOrNull()
        // Then
        assertEquals("South Asia", trimedRegion?.region)
    }
}
