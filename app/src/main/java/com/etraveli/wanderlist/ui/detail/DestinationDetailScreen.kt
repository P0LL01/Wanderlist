package com.etraveli.wanderlist.ui.detail

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.etraveli.wanderlist.R
import com.etraveli.wanderlist.model.Destination
import com.etraveli.wanderlist.model.WeatherCondition
import com.etraveli.wanderlist.ui.components.FlagImage
import kotlin.math.roundToInt
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp

// English map tile source for OpenStreetMap without requiring an API key
val EsriWorldStreetMap = object : OnlineTileSourceBase(
    "EsriWorldStreetMap",
    0,
    18,
    256,
    "",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/"),
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val zoom = MapTileIndex.getZoom(pMapTileIndex)
        val x = MapTileIndex.getX(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        // Esri uses zoom / y / x order
        return "$baseUrl$zoom/$y/$x"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DestinationDetailScreen(
    destination: Destination,
    weatherState: WeatherUiState,
    isFavourite: Boolean,
    myTravel: MyTravelUiState,
    onRetryWeather: () -> Unit,
    onToggleFavourite: () -> Unit,
    onSaveNote: (String) -> Unit,
    onDeleteNote: () -> Unit,
    onInTripChange: (tripId: Long, inTrip: Boolean) -> Unit,
    onDestinationClick: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(destination.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
        ) {
            FlagImage(url = destination.flagUrl, countryName = destination.name, size = 120.dp)

            Text(
                text = destination.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = stringResource(R.string.capital_label, destination.capital),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = destination.region,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = "Lat ${destination.latitude}, lon${destination.longitude}",
                style = MaterialTheme.typography.bodySmall,
            )

            WeatherBlock(weatherState, onRetryWeather)

            // Favourite: strong colour. Not a favourite: the normal tonal colour. Both animate.
            val containerColor by animateColorAsState(
                targetValue = if (isFavourite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.secondaryContainer,
                label = "favouriteButtonContainer",
            )
            val contentColor by animateColorAsState(
                targetValue = if (isFavourite) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSecondaryContainer,
                label = "favouriteButtonContent",
            )
            FilledTonalButton(
                onClick = onToggleFavourite,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = containerColor,
                    contentColor = contentColor,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            ) {
                Text(stringResource(if (isFavourite) R.string.remove_from_favourites else R.string.add_to_favourites))
            }

            // Day 6: notes and trips from the database
            MyTravelSection(
                destination = destination,
                state = myTravel,
                onSaveNote = onSaveNote,
                onDeleteNote = onDeleteNote,
                onInTripChange = onInTripChange,
                onDestinationClick = onDestinationClick,
                modifier = Modifier.padding(top = 8.dp),
            )

            // Interactive OpenStreetMap block for the destination's capital
            DestinationMapBlock(
                latitude = destination.latitude,
                longitude = destination.longitude,
                capitalName = destination.capital,
            )
        }
    }
}

@Composable
fun DestinationMapBlock(
    latitude: Double,
    longitude: Double,
    capitalName: String,
    modifier: Modifier = Modifier,
) {
    // OpenStreetMap requires a user-agent string before loading map tiles
    remember {
        Configuration.getInstance().userAgentValue = "com.etraveli.wanderlist"
        true
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
    ) {
        Text(
            //text = "Map showing the capital: $capitalName",
//            text = buildAnnotatedString {
//                append("Map showing the capital: ")
//                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
//                    append(capitalName)
//                }
//            },
            text = buildAnnotatedString {
                append(stringResource(R.string.capital_map_label))
                append(" ")
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                ) {
                    append(capitalName)
                }
            },
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(top = 5.dp),
        ) {
            AndroidView(
                factory = { ctx ->
                    MapView(ctx).apply {
                        setTileSource(EsriWorldStreetMap)
                        setMultiTouchControls(true)

                        val point = GeoPoint(latitude, longitude)
                        controller.setZoom(5.5)
                        controller.setCenter(point)

                        val marker = Marker(this).apply {
                            position = point
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            title = capitalName
                        }
                        overlays.add(marker)
                    }
                },
                update = { mapView ->
                    val point = GeoPoint(latitude, longitude)
                    mapView.controller.setCenter(point)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
            )
        }
    }
}

    @Composable
    private fun WeatherBlock(
        state: WeatherUiState,
        onRetry: () -> Unit,
        modifier: Modifier = Modifier,
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Text(
                    stringResource(R.string.weather_title),
                    style = MaterialTheme.typography.labelLarge
                )
                when (state) {
                    WeatherUiState.Loading -> CircularProgressIndicator(
                        modifier = Modifier.padding(
                            top = 8.dp
                        )
                    )

                    is WeatherUiState.Success -> {
                        val description = stringResource(state.weather.descriptionRes)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(35.dp),
                            modifier = Modifier.padding(top = 8.dp),
                        ) {
                            Text(
                                text = "${state.weather.temperatureCelsius.roundToInt()} \u00B0C",
                                style = MaterialTheme.typography.displaySmall,
                            )
                            Image(
                                painter = painterResource(id = state.weather.condition.toDrawableRes()),
                                contentDescription = description,
                                modifier = Modifier.size(48.dp),
                            )
                        }
                        Text(description, style = MaterialTheme.typography.bodyLarge)
                    }

                    WeatherUiState.Error -> {
                        Text(stringResource(R.string.weather_error))
                        TextButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
                    }
                }
            }
        }
    }

    @DrawableRes
    private fun WeatherCondition.toDrawableRes(): Int = when (this) {
        WeatherCondition.CLEAR -> R.drawable.sunny_2
        WeatherCondition.CLOUDY -> R.drawable.cloud
        WeatherCondition.OVERCAST -> R.drawable.overcast2
        WeatherCondition.FOGGY -> R.drawable.foggy
        WeatherCondition.RAIN -> R.drawable.rain
        WeatherCondition.SNOW -> R.drawable.snow2
        WeatherCondition.THUNDERSTORM -> R.drawable.thunderstorm4
        else -> R.drawable.unknown
    }