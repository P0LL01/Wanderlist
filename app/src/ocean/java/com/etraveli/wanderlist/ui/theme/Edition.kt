package com.etraveli.wanderlist.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

// The Ocean edition. This file only exists in src/ocean, and src/sunset has its own Edition.kt with
// the same names. Theme.kt (in src/main) uses these names without knowing which edition it is.
//
// Cool colours: blue and coral on a light sky blue. The colours come from Material 3 tonal palettes
// (like https://m3.material.io/theme-builder makes them).
// The colours we do not set (for example the text colours onBackground and onSurface) keep the Material 3
// defaults: near-black text in light, near-white text in dark. Every text has a contrast of at least
// 4.5:1 with the background behind it (the WCAG "AA" level), so it stays easy to read.

/** Blue, with a coral heart and a blue "Surprise me" button, on a light sky blue. */
val EditionLightColors = lightColorScheme(
    // The main colour
    primary = Color(0xFF005DB7), // the dialog buttons, the search field border while typing, the spinners, the "Retry" button
    onPrimary = Color(0xFFFFFFFF), // the text of the "Retry" button
    primaryContainer = Color(0xFFD6E3FF), // behind a flag while it loads
    onPrimaryContainer = Color(0xFF001B3D), // not visible in light: it is the moon in the switch, which is only on in dark
    // The heart and the favourite button
    secondary = Color(0xFFB12D00), // the filled heart, the "Remove from favourites" button
    onSecondary = Color(0xFFFFFFFF), // the text of the "Remove from favourites" button
    secondaryContainer = Color(0xFFFFDBD1), // the "Add to favourites" button, the "Favourites only" chip when on
    onSecondaryContainer = Color(0xFF3B0900), // the text of these two
    // The accent. Ocean has no extra colour for it: it uses the main blue
    tertiary = Color(0xFF005DB7), // the "Surprise me" button
    onTertiary = Color(0xFFFFFFFF), // the icon and text of the "Surprise me" button
    // The backgrounds
    background = Color(0xFFECF0FF), // behind the list and the detail screen
    surface = Color(0xFFECF0FF), // the top bar
    surfaceContainerHigh = Color(0xFFDAE2F9), // the "Surprise me" dialog
    surfaceContainerHighest = Color(0xFFD1DAF0), // the cards, the weather card, the switch when off
)

/** Light blue, with a soft coral heart, on a deep navy. */
val EditionDarkColors = darkColorScheme(
    // The main colour
    primary = Color(0xFFA9C7FF),
    onPrimary = Color(0xFF003063),
    primaryContainer = Color(0xFF00468C),
    onPrimaryContainer = Color(0xFFD6E3FF),
    // The heart and the favourite button
    secondary = Color(0xFFFFB5A0),
    onSecondary = Color(0xFF601400),
    secondaryContainer = Color(0xFF872000),
    onSecondaryContainer = Color(0xFFFFDBD1),
    // The accent
    tertiary = Color(0xFFA9C7FF),
    onTertiary = Color(0xFF003063),
    // The backgrounds
    background = Color(0xFF121C2B),
    surface = Color(0xFF121C2B),
    surfaceContainerHigh = Color(0xFF212A3A),
    surfaceContainerHighest = Color(0xFF2C3546),
)

/** Stretch 6: Ocean shows round flags. */
val EditionFlagShape: Shape = CircleShape
