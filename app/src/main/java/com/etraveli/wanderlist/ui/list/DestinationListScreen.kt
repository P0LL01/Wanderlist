package com.etraveli.wanderlist.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.etraveli.wanderlist.R
import com.etraveli.wanderlist.ui.components.EmptyMessage
import com.etraveli.wanderlist.ui.components.ErrorMessage
import com.etraveli.wanderlist.ui.components.LoadingIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DestinationListScreen(
    state: ListUiState,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    onQueryChange: (String) -> Unit,
    onFavouritesOnlyChange: (Boolean) -> Unit,
    onToggleFavourite: (String) -> Unit,
    onDestinationClick: (String) -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onSurpriseMe: () -> Unit,
    onDismissSurprise: () -> Unit,
    onTripsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        // The FAB floats over the content, bottom right. Only when there is something to pick from.
        floatingActionButton = {
            if (state.loadState == LoadState.Content && state.visibleDestinations.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = onSurpriseMe,
                    // The accent colour of the edition (tertiary), so the button stands out from the cards
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                    icon = { Icon(painterResource(R.drawable.ic_surprise), contentDescription = null) },
                    text = { Text(stringResource(R.string.surprise_me)) },
                )
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.app_name))
                        // The same name in both editions, a different text: src/<edition>/res/values/strings.xml
                        Text(
                            text = stringResource(R.string.edition_tagline),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onTripsClick) {
                        Icon(Icons.Filled.Place, contentDescription = stringResource(R.string.my_trips))
                    }
                    // The label tells which theme is on now
                    Text(
                        text = stringResource(if (darkTheme) R.string.dark_theme else R.string.light_theme),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Switch(
                        checked = darkTheme,
                        onCheckedChange = onDarkThemeChange,
                        // An icon inside the moving circle (the "thumb"): a moon when dark, a sun when light
                        thumbContent = {
                            Icon(
                                painter = painterResource(if (darkTheme) R.drawable.ic_dark_mode else R.drawable.ic_light_mode),
                                contentDescription = null, // the label next to the switch already says it
                                modifier = Modifier.size(SwitchDefaults.IconSize),
                            )
                        },
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                },
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)

        // `when` on a sealed interface: the compiler forces us to handle every case
        when (state.loadState) {
            LoadState.Loading -> LoadingIndicator(contentModifier)
            is LoadState.Error -> ErrorMessage(stringResource(state.loadState.messageRes), onRetry, contentModifier)
            LoadState.Content -> DestinationList(
                state = state,
                onQueryChange = onQueryChange,
                onFavouritesOnlyChange = onFavouritesOnlyChange,
                onToggleFavourite = onToggleFavourite,
                onDestinationClick = onDestinationClick,
                onRefresh = onRefresh,
                modifier = contentModifier,
            )
        }

        // The dialog is state: it is on screen exactly as long as state.surprise is not null
        state.surprise?.let { destination ->
            SurpriseDialog(
                destination = destination,
                nextDestination = state.nextSurprise,
                onOpenDetails = {
                    onDismissSurprise() // close it first, so it is not there when we come back
                    onDestinationClick(destination.iso2)
                },
                onAnotherOne = onSurpriseMe,
                onDismiss = onDismissSurprise,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DestinationList(
    state: ListUiState,
    onQueryChange: (String) -> Unit,
    onFavouritesOnlyChange: (Boolean) -> Unit,
    onToggleFavourite: (String) -> Unit,
    onDestinationClick: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            label = { Text(stringResource(R.string.search_destinations)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            FilterChip(
                selected = state.favouritesOnly,
                onClick = { onFavouritesOnlyChange(!state.favouritesOnly) },
                label = { Text(stringResource(R.string.favourites_only)) },
            )
            Spacer(Modifier.weight(1f))
            LastUpdatedText(millis = state.lastUpdatedMillis, modifier = Modifier.padding(start = 8.dp))
        }

        // Pull the list down to load it again. The spinner comes from the top while isRefreshing is true.
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            when {
                state.favouritesOnly && state.favourites.isEmpty() ->
                    EmptyMessage(stringResource(R.string.no_favourites_yet))
                state.visibleDestinations.isEmpty() -> EmptyMessage(stringResource(R.string.no_destinations_found))
                else -> LazyColumn(
                    // Extra space at the bottom, so the FAB does not cover the last card
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // key = a stable id, so Compose can keep item state when the list changes
                    items(state.visibleDestinations, key = { it.iso2 }) { destination ->
                        DestinationCard(
                            destination = destination,
                            isFavourite = destination.iso2 in state.favourites,
                            onClick = { onDestinationClick(destination.iso2) },
                            onToggleFavourite = { onToggleFavourite(destination.iso2) },
                        )
                    }
                }
            }
        }
    }
}