package com.etraveli.wanderlist.model

import com.etraveli.wanderlist.R
import junit.framework.TestCase.assertEquals
import org.junit.Test

class WeatherDescriptionTest {
    @Test
    fun `checks if code 0 returns clear sky()`() {
        // Given
        val code = 0
        // When
        val outcome = weatherDescription(0)

        // Then
        assertEquals(R.string.weather_clear_sky, outcome)
    }

    @Test
    fun `checks if codes 61-67 return rain`() {
        // Given
        for(code in 61..67){
            // When
            val result = weatherDescription(code)

            // Then
            assertEquals("Expected rain for weather code $code", R.string.weather_rain, result)
        }
    }

    @Test
    fun `checks if code 1234 is weatherUnknown()`() {
        // Given
        val code = 1234
        // When
        val outcome = weatherDescription(1234)

        // Then
        assertEquals(R.string.weather_unknown, outcome)
    }
}