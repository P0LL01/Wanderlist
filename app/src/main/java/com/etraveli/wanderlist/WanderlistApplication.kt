package com.etraveli.wanderlist

import android.app.Application
import android.content.Context
import com.etraveli.wanderlist.data.AppDestinationRepository
import com.etraveli.wanderlist.data.DestinationRepository
import com.etraveli.wanderlist.data.TravelRepository
import com.etraveli.wanderlist.data.local.DestinationsCache
import com.etraveli.wanderlist.data.local.FavouritesStore
import com.etraveli.wanderlist.data.local.SettingsStore
import com.etraveli.wanderlist.data.local.WanderlistDatabase
import com.etraveli.wanderlist.data.local.wanderlistDataStore
import com.etraveli.wanderlist.data.remote.WanderlistApi
import com.etraveli.wanderlist.data.remote.createHttpClient

/**
 * Creates the long-lived objects once and hands them out. (Big apps use a library such as
 * Hilt for this; doing it by hand first shows what those libraries actually do.)
 */
class AppContainer(context: Context) {
    private val dataStore = context.wanderlistDataStore
    private val database = WanderlistDatabase.create(context)

    val favouritesStore = FavouritesStore(dataStore)
    val settingsStore = SettingsStore(dataStore)
    val repository : DestinationRepository = AppDestinationRepository(
        api = WanderlistApi(createHttpClient()),
        cache = DestinationsCache(database.destinationDao(), dataStore),
    )
    val travelRepository = TravelRepository(
        destinationDao = database.destinationDao(),
        noteDao = database.noteDao(),
        tripDao = database.tripDao(),
    )
}

/** Android creates this class once, before any screen. It is registered in AndroidManifest.xml. */
class WanderlistApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
