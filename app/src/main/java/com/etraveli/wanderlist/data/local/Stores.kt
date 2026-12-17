package com.etraveli.wanderlist.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.etraveli.wanderlist.model.Destination
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** One DataStore file ("wanderlist.preferences_pb") for the whole app. */
val Context.wanderlistDataStore: DataStore<Preferences> by preferencesDataStore(name = "wanderlist")

/** Remembers which destinations are favourites, even after the app is closed. */
class FavouritesStore(private val dataStore: DataStore<Preferences>) {

    private val key = stringSetPreferencesKey("favourites")

    /** A Flow emits a new value every time the stored data changes. */
    val favourites: Flow<Set<String>> = dataStore.data.map { it[key] ?: emptySet() }

    suspend fun toggle(iso2: String) {
        dataStore.edit { prefs ->
            val current = prefs[key] ?: emptySet()
            prefs[key] = if (iso2 in current) current - iso2 else current + iso2
        }
    }
}

/**
 * Saves the last downloaded list in the database, so the app still has data offline.
 * The time of the download is one small value, so it stays in DataStore.
 */
class DestinationsCache(
    private val dao: DestinationDao,
    private val dataStore: DataStore<Preferences>,
) {
    private val savedAtKey = longPreferencesKey("destinations_saved_at")

    /** When the list was saved, in milliseconds since 1 January 1970 (UTC). null = nothing saved yet. */
    val savedAt: Flow<Long?> = dataStore.data.map { it[savedAtKey] }

    /** The saved list, or null if there is none (an empty table). */
    suspend fun read(): List<Destination>? =
        dao.getAll().map { it.toDestination() }.ifEmpty { null }

    suspend fun write(destinations: List<Destination>, savedAtMillis: Long) {
        // Every region once, before the destinations that point to it
        val regions = destinations.map { RegionEntity(it.region) }.distinct()
        dao.saveAll(regions, destinations.map { it.toEntity() })
        // Two stores now, so two saves, and the list goes first. If the app dies in between, the list
        // is new and the time is old: better than a new time on an old list.
        dataStore.edit { prefs -> prefs[savedAtKey] = savedAtMillis }
    }
}

/** Remembers the theme the user picked: true = dark, false = light, null = not picked yet. */
class SettingsStore(private val dataStore: DataStore<Preferences>) {

    private val darkThemeKey = booleanPreferencesKey("dark_theme")

    val darkTheme: Flow<Boolean?> = dataStore.data.map { it[darkThemeKey] }

    suspend fun setDarkTheme(dark: Boolean) {
        dataStore.edit { prefs -> prefs[darkThemeKey] = dark }
    }
}
