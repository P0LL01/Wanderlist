package com.etraveli.wanderlist.ui.list

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.etraveli.wanderlist.model.Destination
import com.etraveli.wanderlist.model.sampleDestinations
import com.etraveli.wanderlist.ui.components.FavouriteButton
import com.etraveli.wanderlist.ui.components.FlagImage
import com.etraveli.wanderlist.ui.theme.WanderlistTheme

@Composable
fun DestinationCard(
    destination: Destination,
    isFavourite: Boolean,
    onClick: () -> Unit,
    onToggleFavourite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(16.dp)

    Card(
        shape = cardShape,
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .combinedClickable(
                onClick = onClick,
                onDoubleClick = onToggleFavourite,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
        ) {
            FlagImage(url = destination.flagUrl, countryName = destination.name)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = destination.name, style = MaterialTheme.typography.titleMedium)
                Text(text = destination.capital, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = destination.region,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FavouriteButton(isFavourite = isFavourite, onClick = onToggleFavourite)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DestinationCardPreview() {
    WanderlistTheme {
        DestinationCard(
            destination = sampleDestinations.first(),
            isFavourite = true,
            onClick = {},
            onToggleFavourite = {},
            modifier = Modifier
                .padding(16.dp)
                .width(360.dp),
        )
    }
}