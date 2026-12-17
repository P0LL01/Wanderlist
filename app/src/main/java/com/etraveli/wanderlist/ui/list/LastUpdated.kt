package com.etraveli.wanderlist.ui.list

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.etraveli.wanderlist.R
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Turns a moment (milliseconds since 1 January 1970, UTC) into text such as "24 Nov 2026, 14:05",
 * written the way people write dates in [locale], in the time zone of the phone.
 * A plain function, not a composable: easy to try out and to test.
 */
fun formatLastUpdated(millis: Long, locale: Locale, zone: ZoneId = ZoneId.systemDefault()): String =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .withLocale(locale)
        .format(Instant.ofEpochMilli(millis).atZone(zone))

/** "Updated 24 Nov 2026, 14:05". Shows nothing when the time is not known. */
@Composable
fun LastUpdatedText(millis: Long?, modifier: Modifier = Modifier) {
    if (millis == null) return
    // The language of the phone (it changes when the user picks another language)
    val locale = LocalConfiguration.current.locales[0]
    val time = remember(millis, locale) { formatLastUpdated(millis, locale) }
    Text(
        text = stringResource(R.string.last_updated, time),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun LastUpdatedTextPreview() {
    LastUpdatedText(millis = 1_795_000_000_000)
}

@Preview(showBackground = true, locale = "el")
@Composable
private fun LastUpdatedTextGreekPreview() {
    LastUpdatedText(millis = 1_795_000_000_000)
}
