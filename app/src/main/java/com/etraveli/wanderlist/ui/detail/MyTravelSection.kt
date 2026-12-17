package com.etraveli.wanderlist.ui.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.etraveli.wanderlist.R
import com.etraveli.wanderlist.model.Destination
import com.etraveli.wanderlist.model.Note
import com.etraveli.wanderlist.model.Trip
import com.etraveli.wanderlist.model.sampleDestinations
import com.etraveli.wanderlist.ui.components.FlagImage
import com.etraveli.wanderlist.ui.list.formatLastUpdated

/**
 * The part of the detail screen with YOUR data from the database: the note (one-to-one),
 * the trips (many-to-many) and the other destinations in the region (one-to-many).
 */
@Composable
fun MyTravelSection(
    destination: Destination,
    state: MyTravelUiState,
    onSaveNote: (String) -> Unit,
    onDeleteNote: () -> Unit,
    onInTripChange: (tripId: Long, inTrip: Boolean) -> Unit,
    onDestinationClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Which dialog is open is simple UI state: it lives here, not in the ViewModel
    var editingNote by rememberSaveable { mutableStateOf(false) }
    var choosingTrips by rememberSaveable { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        NoteCard(note = state.note, onEdit = { editingNote = true })
        OutlinedButton(onClick = { choosingTrips = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Place, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
            Text(
                if (state.tripIds.isEmpty()) {
                    stringResource(R.string.add_to_trip)
                } else {
                    stringResource(R.string.in_trips, state.tripIds.size)
                },
            )
        }
        SameRegionRow(
            region = destination.region,
            destinations = state.sameRegion,
            onDestinationClick = onDestinationClick,
        )
    }

    if (editingNote) {
        NoteDialog(
            initialText = state.note?.text.orEmpty(),
            canDelete = state.note != null,
            onSave = { text ->
                onSaveNote(text)
                editingNote = false
            },
            onDelete = {
                onDeleteNote()
                editingNote = false
            },
            onDismiss = { editingNote = false },
        )
    }
    if (choosingTrips) {
        AddToTripDialog(
            trips = state.trips,
            tripIds = state.tripIds,
            onInTripChange = onInTripChange,
            onDismiss = { choosingTrips = false },
        )
    }
}

@Composable
private fun NoteCard(note: Note?, onEdit: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(stringResource(R.string.my_note), style = MaterialTheme.typography.labelLarge)
            Text(
                text = note?.text ?: stringResource(R.string.no_note_yet),
                style = MaterialTheme.typography.bodyLarge,
                color = if (note == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 8.dp),
            )
            note?.updatedAtMillis?.let { millis ->
                val locale = LocalConfiguration.current.locales[0]
                val time = remember(millis, locale) { formatLastUpdated(millis, locale) }
                Text(
                    text = stringResource(R.string.note_edited, time),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            TextButton(onClick = onEdit, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(if (note == null) R.string.add_note else R.string.edit_note))
            }
        }
    }
}

@Composable
private fun NoteDialog(
    initialText: String,
    canDelete: Boolean,
    onSave: (String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var text by rememberSaveable { mutableStateOf(initialText) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.my_note)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text(stringResource(R.string.note_placeholder)) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(text) }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            Row {
                if (canDelete) {
                    TextButton(onClick = onDelete) { Text(stringResource(R.string.delete)) }
                }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
            }
        },
    )
}

@Composable
private fun AddToTripDialog(
    trips: List<Trip>,
    tripIds: Set<Long>,
    onInTripChange: (tripId: Long, inTrip: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_to_trip)) },
        text = {
            if (trips.isEmpty()) {
                Text(stringResource(R.string.no_trips_to_choose))
            } else {
                Column {
                    trips.forEach { trip ->
                        val inTrip = trip.id in tripIds
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onInTripChange(trip.id, !inTrip) },
                        ) {
                            Checkbox(checked = inTrip, onCheckedChange = { onInTripChange(trip.id, it) })
                            Text(trip.name, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
        },
    )
}

@Composable
private fun SameRegionRow(
    region: String,
    destinations: List<Destination>,
    onDestinationClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (destinations.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.also_in_region, region),
            style = MaterialTheme.typography.labelLarge,
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            items(destinations, key = { it.iso2 }) { destination ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(72.dp)
                        .clickable { onDestinationClick(destination.iso2) },
                ) {
                    FlagImage(url = destination.flagUrl, countryName = destination.name)
                    Text(
                        text = destination.name,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MyTravelSectionPreview() {
    MyTravelSection(
        destination = sampleDestinations[2],
        state = MyTravelUiState(
            note = Note(text = "Pasteis de nata in Belem. Tram 28 early in the morning.", updatedAtMillis = 1_795_000_000_000),
            sameRegion = sampleDestinations.filter { it.region == "Europe & Central Asia" && it.iso2 != "PT" },
            tripIds = setOf(1L),
        ),
        onSaveNote = {},
        onDeleteNote = {},
        onInTripChange = { _, _ -> },
        onDestinationClick = {},
        modifier = Modifier.padding(16.dp),
    )
}
