package com.etraveli.wanderlist.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.etraveli.wanderlist.R

// The colours (EditionLightColors, EditionDarkColors) are in Edition.kt: one file per edition,
// in src/ocean and src/sunset.

/**
 * The font of the edition. res/font/brand_font.ttf is a different file in src/ocean and src/sunset.
 * It is a "variable" font: one file that can draw every weight. Stretch 7 asks for three of them.
 */
private val BrandFont = FontFamily(
    Font(R.font.brand_font, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.brand_font, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.brand_font, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
)

/** The Material text styles (sizes, weights), all with [font]. */
private fun Typography.withFont(font: FontFamily) = Typography(
    displayLarge = displayLarge.copy(fontFamily = font),
    displayMedium = displayMedium.copy(fontFamily = font),
    displaySmall = displaySmall.copy(fontFamily = font),
    headlineLarge = headlineLarge.copy(fontFamily = font),
    headlineMedium = headlineMedium.copy(fontFamily = font),
    headlineSmall = headlineSmall.copy(fontFamily = font),
    titleLarge = titleLarge.copy(fontFamily = font),
    titleMedium = titleMedium.copy(fontFamily = font),
    titleSmall = titleSmall.copy(fontFamily = font),
    bodyLarge = bodyLarge.copy(fontFamily = font),
    bodyMedium = bodyMedium.copy(fontFamily = font),
    bodySmall = bodySmall.copy(fontFamily = font),
    labelLarge = labelLarge.copy(fontFamily = font),
    labelMedium = labelMedium.copy(fontFamily = font),
    labelSmall = labelSmall.copy(fontFamily = font),
)

/** One place for colours, shapes and typography, so every screen looks the same. */
@Composable
fun WanderlistTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // res/values/dimens.xml, or the edition's own dimens.xml when it has one
    val corner = RoundedCornerShape(dimensionResource(R.dimen.corner_radius))
    MaterialTheme(
        colorScheme = if (darkTheme) EditionDarkColors else EditionLightColors,
        // Cards use "medium", chips "small", text fields "extraSmall", the FAB "large", dialogs "extraLarge"
        shapes = Shapes(
            extraSmall = corner,
            small = corner,
            medium = corner,
            large = corner,
            extraLarge = corner,
        ),
        typography = Typography().withFont(BrandFont),
        content = content,
    )
}