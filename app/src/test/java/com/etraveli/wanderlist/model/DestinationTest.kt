package com.etraveli.wanderlist.model

import junit.framework.TestCase.assertEquals
import org.junit.Test

class DestinationTest {
    @Test
    fun `given a destination, when asking for the flag url, then it uses the lowercase iso code`() {
        // Given
        val destination = Destination("GR", "Greece", "Athens", "Europe & Central Asia", 37.98, 23.73)

        // When
        val url = destination.flagUrl

        // Then
        assertEquals("https://flagcdn.com/w320/gr.png", url)
    }

    @Test
    fun `describe formats name capital and region`() {
        // Given
        val destination = Destination("GR", "Greece", "Athens", "Europe & Central Asia", 37.98, 23.73)

        // When
        val text = destination.describe()

        // Then
        assertEquals("Greece - capital Athens (Europe & Central Asia)", text)
    }
}

