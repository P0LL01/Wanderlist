package com.etraveli.wanderlist.ui.trips

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.etraveli.wanderlist.R
import com.etraveli.wanderlist.model.Trip
import com.etraveli.wanderlist.model.sampleDestinations
import com.etraveli.wanderlist.ui.components.EmptyMessage
import com.etraveli.wanderlist.ui.components.FlagImage

/** All your trips. Create one with the button, rename or delete it with the icons on its card. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripsScreen(
    trips: List<Trip>,
    onCreateTrip: (String) -> Unit,
    onRenameTrip: (Trip, String) -> Unit,
    onDeleteTrip: (Trip) -> Unit,
    onDeleteAllTrips: () -> Unit,
    onDestinationClick: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var creating by rememberSaveable { mutableStateOf(false) }
    // The id of the trip being renamed (an id survives a rotation, a Trip object would need more work)
    var renamingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var confirmingDeleteAll by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.my_trips)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    if (trips.isNotEmpty()) {
                        TextButton(onClick = { confirmingDeleteAll = true }) {
                            Text(stringResource(R.string.delete_all))
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { creating = true },
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.new_trip)) },
            )
        },
    ) { innerPadding ->
        if (trips.isEmpty()) {
            EmptyMessage(stringResource(R.string.no_trips_yet), Modifier.padding(innerPadding))
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                items(trips, key = { it.id }) { trip ->
                    TripCard(
                        trip = trip,
                        onRename = { renamingId = trip.id },
                        onDelete = { onDeleteTrip(trip) },
                        onDestinationClick = onDestinationClick,
                    )
                }
            }
        }
    }

    if (creating) {
        TripNameDialog(
            title = stringResource(R.string.new_trip),
            initialName = "",
            onSave = { name ->
                onCreateTrip(name)
                creating = false
            },
            onDismiss = { creating = false },
        )
    }
    trips.firstOrNull { it.id == renamingId }?.let { trip ->
        TripNameDialog(
            title = stringResource(R.string.rename_trip),
            initialName = trip.name,
            onSave = { name ->
                onRenameTrip(trip, name)
                renamingId = null
            },
            onDismiss = { renamingId = null },
        )
    }
    if (confirmingDeleteAll) {
        AlertDialog(
            onDismissRequest = { confirmingDeleteAll = false },
            title = { Text(stringResource(R.string.delete_all_trips_question)) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteAllTrips()
                    confirmingDeleteAll = false
                }) { Text(stringResource(R.string.delete_all)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmingDeleteAll = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun TripCard(
    trip: Trip,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onDestinationClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 16.dp, end = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(trip.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(R.string.trip_destination_count, trip.destinations.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onRename) {
                    Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.rename_trip))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete_trip))
                }
            }
            if (trip.destinations.isEmpty()) {
                Text(
                    text = stringResource(R.string.trip_is_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp, end = 12.dp),
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(top = 8.dp, end = 12.dp),
                ) {
                    items(trip.destinations, key = { it.iso2 }) { destination ->
                        FlagImage(
                            url = destination.flagUrl,
                            countryName = destination.name,
                            size = 40.dp,
                            modifier = Modifier.clickable { onDestinationClick(destination.iso2) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TripNameDialog(
    title: String,
    initialName: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.trip_name)) },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(name) }, enabled = name.isNotBlank()) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun TripsScreenPreview() {
    TripsScreen(
        trips = listOf(
            Trip(1, "Summer 2027", 0, sampleDestinations.take(4)),
            Trip(2, "Weekend away", 0, emptyList()),
        ),
        onCreateTrip = {},
        onRenameTrip = { _, _ -> },
        onDeleteTrip = {},
        onDeleteAllTrips = {},
        onDestinationClick = {},
        onBack = {},
    )
}
