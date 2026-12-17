package com.etraveli.wanderlist.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.etraveli.wanderlist.R
import com.etraveli.wanderlist.ui.theme.EditionFlagShape

/** Downloads and shows the flag. While it loads, the coloured background is visible. */
@Composable
fun FlagImage(
    url: String,
    countryName: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
) {
    AsyncImage(
        model = url,
        contentDescription = stringResource(R.string.flag_of, countryName),
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(EditionFlagShape) // round or square: each edition decides (Edition.kt)
            .background(MaterialTheme.colorScheme.primaryContainer),
    )
}
