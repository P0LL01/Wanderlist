package com.etraveli.wanderlist.ui

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.etraveli.wanderlist.R
import com.etraveli.wanderlist.WanderlistApplication
import com.etraveli.wanderlist.ui.detail.DestinationDetailScreen
import com.etraveli.wanderlist.ui.detail.MyTravelViewModel
import com.etraveli.wanderlist.ui.detail.WeatherViewModel
import com.etraveli.wanderlist.ui.list.DestinationListScreen
import com.etraveli.wanderlist.ui.list.DestinationsViewModel
import com.etraveli.wanderlist.ui.list.FavouriteEvent
import com.etraveli.wanderlist.ui.trips.TripsScreen
import com.etraveli.wanderlist.ui.trips.TripsViewModel
import kotlinx.serialization.Serializable


// The screens of the app. Each route is a type, so the compiler checks every navigate() call.

/** The list of destinations. No arguments, so an object is enough. */
@Serializable
object ListRoute

/** The detail screen for one destination. The argument is a normal property. */
@Serializable
data class DetailRoute(val iso2: String)

/** Your trips (day 6). */
@Serializable
object TripsRoute

/** The root of the UI: owns the navigation and connects screens to the ViewModel. */
@Composable
fun WanderlistApp(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    viewModel: DestinationsViewModel = viewModel(factory = DestinationsViewModel.Factory),
) {
    // ~~~ Application Update ~~~
    // This way when a country is tapped, details page opens up and the user can add it as his/hers
    // favourite with the "Add to favourites" button. Also they can remove it by pressing the same
    // button. No need to press on to the heart icon.

    // ~~~ Code explanation ~~~
    // NavController keeps track of the back stack of the app. NavHost swaps screens according
    // to the users input. Ex: tell the app that the startDestination -> is the destination list
    // When a user taps a country card, the app passes that country's two-letter iso2 code through
    // DetailRoute so the detail screen can look up the matching destination and share the exact same
    // favourite state with the list.

    val navController = rememberNavController()
    val context = LocalContext.current
    // Texts come from LocalResources: it follows the current configuration (e.g. the language)
    val resources = LocalResources.current
    val container = (context.applicationContext as WanderlistApplication).container
    val repository = container.repository
    // Turns the StateFlow into Compose State; stops collecting when the app is in the background
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Runs once (and keeps running) while WanderlistApp is on screen: shows a toast for every event
    LaunchedEffect(viewModel) {
        viewModel.favouriteEvents.collect { event ->
            val message = when (event) {
                is FavouriteEvent.Added -> resources.getString(R.string.added_to_favourites, event.name)
                is FavouriteEvent.Removed -> resources.getString(R.string.removed_from_favourites, event.name)
            }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    NavHost(navController = navController, startDestination = ListRoute) {

        // The destination list is passed to ViewModel,  only change from previous usage is the
        // onDEstinationClick -> when the user taps the destination card, it redirects to the
        // details screen.
        composable<ListRoute> {
            DestinationListScreen(
                state = state,
                darkTheme = darkTheme,
                onDarkThemeChange = onDarkThemeChange,
                onQueryChange = viewModel::onQueryChange,
                onFavouritesOnlyChange = viewModel::onFavouritesOnlyChange,
                onToggleFavourite = viewModel::onToggleFavourite,
                onDestinationClick = { iso2 -> navController.navigate(DetailRoute(iso2)) },
                onRetry = viewModel::load,
                onRefresh = viewModel::refresh,
                onSurpriseMe = viewModel::onSurpriseMe,
                onDismissSurprise = viewModel::onDismissSurprise,
                onTripsClick = { navController.navigate(TripsRoute) },
            )
        }
        composable<DetailRoute> { backStackEntry ->
            val iso2 = backStackEntry.toRoute<DetailRoute>().iso2
            val destination = state.destinations.firstOrNull { it.iso2 == iso2 }

            // ~~~ Weather ViewModel & State Wiring ~~~  (Task 8c-d)
            // 1. Grabs the shared DestinationRepository from the Application's AppContainer.
            // 2. Creates/retrieves a WeatherViewModel scoped to this specific country (key = destination.iso2)
            //    so navigating to a different country creates a fresh ViewModel instead of reusing old weather.
            // 3. Collects the WeatherUiState StateFlow so the UI automatically updates as the network call
            //    transitions from Loading -> Success (or Error), while surviving screen rotations.

            if (destination != null) {
                // One WeatherViewModel per detail screen, created with the destination it needs
                val weatherViewModel: WeatherViewModel = viewModel(
                    key = destination.iso2,
                    factory = WeatherViewModel.factory(repository, destination),
                )
                val weatherState by weatherViewModel.state.collectAsStateWithLifecycle()
                // Your note and trips for this destination, from the database
                val myTravelViewModel: MyTravelViewModel = viewModel(
                    key = "myTravel-${destination.iso2}",
                    factory = MyTravelViewModel.factory(container.travelRepository, destination),
                )
                val myTravelState by myTravelViewModel.state.collectAsStateWithLifecycle()
                DestinationDetailScreen(
                    destination = destination,
                    weatherState = weatherState,
                    onRetryWeather = weatherViewModel::load,
                    isFavourite = destination.iso2 in state.favourites,
                    onToggleFavourite = { viewModel.onToggleFavourite(destination.iso2) },
                    myTravel = myTravelState,
                    onSaveNote = myTravelViewModel::onSaveNote,
                    onDeleteNote = myTravelViewModel::onDeleteNote,
                    onInTripChange = myTravelViewModel::onInTripChange,
                    onDestinationClick = { iso2 -> navController.navigate(DetailRoute(iso2)) },
                    onBack = { navController.popBackStack() },
                )
            }
        }
        composable<TripsRoute> {
            val tripsViewModel: TripsViewModel = viewModel(factory = TripsViewModel.Factory)
            val trips by tripsViewModel.trips.collectAsStateWithLifecycle()
            TripsScreen(
                trips = trips,
                onCreateTrip = tripsViewModel::onCreateTrip,
                onRenameTrip = tripsViewModel::onRenameTrip,
                onDeleteTrip = tripsViewModel::onDeleteTrip,
                onDeleteAllTrips = tripsViewModel::onDeleteAllTrips,
                onDestinationClick = { iso2 -> navController.navigate(DetailRoute(iso2)) },
                onBack = { navController.popBackStack() },
            )
        }
    }
}
