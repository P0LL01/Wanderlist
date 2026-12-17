package com.etraveli.wanderlist.ui.list

import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.util.Locale

/**
 * `formatLastUpdated` takes the locale and the time zone as parameters (with defaults) instead of
 * reading them from the phone inside the function. That is what makes it testable: the test decides
 * the "where" and gets the same answer on every computer.
 */
class FormatLastUpdatedTest {

    // 24 Nov 2026, 14:05 in UTC
    private val moment = 1_795_529_100_000L
    private val utc = ZoneId.of("UTC")

    @Test
    fun `given a moment, when formatting it in utc, then it shows that time and year`() {
        // When
        val text = formatLastUpdated(moment, Locale.UK, utc)

        // Then
        assertTrue(text, "14:05" in text)
        assertTrue(text, "2026" in text)
    }

    @Test
    fun `given the same moment, when formatting it in tokyo, then it is another clock time`() {
        // TODO 2b: The same moment in ZoneId.of("Asia/Tokyo") (UTC + 9) is 23:05. Check that the text contains "23:05".  DONE✅DONE✅
        //
        // Given
        val tokyo = ZoneId.of("Asia/Tokyo")
        // When
        val text = formatLastUpdated(moment, Locale.UK, tokyo)
        // Then
        assertTrue(text,"23:05" in text )
    }

    @Test
    fun `given two languages, when formatting the same moment, then the text follows the language`() {
        // TODO 2b: Format once with Locale.UK and once with Locale.forLanguageTag("el"). The texts must differ,  DONE✅DONE✅
        // and the Greek one contains "Νοε" (November). Use assertNotEquals and assertTrue.
        //
        // Given
        val englishText = "Nov"
        val greekText = "Νοε"
        // When

        val formatedEnglishText = formatLastUpdated(moment, Locale.UK, utc)
        val formatedGreekText = formatLastUpdated(moment, Locale.forLanguageTag("el"), utc)
        // Then
        assertNotEquals(formatedEnglishText, "Νοε" in formatedEnglishText)
        assertTrue(formatedGreekText, "Νοε" in formatedGreekText)
    }

    @Test
    fun `given epoch zero, when formatting it, then it is the start of 1970`() {
        // TODO 2b: Millisecond 0 is 1 January 1970 (UTC). Check that the text contains "1970".  DONE✅DONE✅
        //
        // Given
        val newTime = 0L
        // When
        val firstMillisecond = formatLastUpdated(newTime, Locale.UK, utc)
        // Then
        assertTrue(firstMillisecond, "1970" in firstMillisecond)
    }
}
