package com.etraveli.wanderlist.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

// The Sunset edition. Same names as src/ocean/.../Edition.kt, different values.
//
// Earthy colours: olive green, brick red and teal on a pale green off-white. They are muted (not very
// saturated), so they are calm to look at for a long time. The colours come from Material 3 tonal palettes
// (like https://m3.material.io/theme-builder makes them).
// The colours we do not set (for example the text colours onBackground and onSurface) keep the Material 3
// defaults: near-black text in light, near-white text in dark. Every text has a contrast of at least
// 4.5:1 with the background behind it (the WCAG "AA" level), so it stays easy to read.

/** Olive green, with a brick-red heart and a teal "Surprise me" button, on a pale green off-white. */
val EditionLightColors = lightColorScheme(
    // The main colour
    primary = Color(0xFF4C662B), // the dialog buttons, the search field border while typing, the spinners, the "Retry" button
    onPrimary = Color(0xFFFFFFFF), // the text of the "Retry" button
    primaryContainer = Color(0xFFCDEDA3), // behind a flag while it loads
    onPrimaryContainer = Color(0xFF354E16), // not visible in light: it is the moon in the switch, which is only on in dark
    // The heart and the favourite button
    secondary = Color(0xFF944839), // the filled heart, the "Remove from favourites" button
    onSecondary = Color(0xFFFFFFFF), // the text of the "Remove from favourites" button
    secondaryContainer = Color(0xFFFFDAD3), // the "Add to favourites" button, the "Favourites only" chip when on
    onSecondaryContainer = Color(0xFF763224), // the text of these two
    // The accent
    tertiary = Color(0xFF386663), // the "Surprise me" button
    onTertiary = Color(0xFFFFFFFF), // the icon and text of the "Surprise me" button
    // The backgrounds
    background = Color(0xFFF9FAEF), // behind the list and the detail screen
    surface = Color(0xFFF9FAEF), // the top bar
    surfaceContainerHigh = Color(0xFFE8E9DE), // the "Surprise me" dialog
    surfaceContainerHighest = Color(0xFFE2E3D8), // the cards, the weather card, the switch when off
)

/** Light olive, with a soft rose heart and a light teal "Surprise me" button, on a green-tinted near-black. */
val EditionDarkColors = darkColorScheme(
    // The main colour
    primary = Color(0xFFB1D18A),
    onPrimary = Color(0xFF1F3701),
    primaryContainer = Color(0xFF354E16),
    onPrimaryContainer = Color(0xFFCDEDA3),
    // The heart and the favourite button
    secondary = Color(0xFFFFB4A5),
    onSecondary = Color(0xFF591C10),
    secondaryContainer = Color(0xFF763224),
    onSecondaryContainer = Color(0xFFFFDAD3),
    // The accent
    tertiary = Color(0xFFA0D0CB),
    onTertiary = Color(0xFF003735),
    // The backgrounds
    background = Color(0xFF12140E),
    surface = Color(0xFF12140E),
    surfaceContainerHigh = Color(0xFF282B24),
    surfaceContainerHighest = Color(0xFF33362E),
)

/** Stretch 6: Sunset shows flags as small rectangles with slightly rounded corners. */
val EditionFlagShape: Shape = RoundedCornerShape(4.dp)
