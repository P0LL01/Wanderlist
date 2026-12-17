package com.etraveli.wanderlist.testutil

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import org.junit.rules.TemporaryFolder

/**
 * A real DataStore, in a temporary file that JUnit deletes after the test.
 * Not everything must be faked: a DataStore on your computer is fast and behaves like the real one.
 * (The file name must end with ".preferences_pb".)
 */
fun testDataStore(scope: CoroutineScope, folder: TemporaryFolder): DataStore<Preferences> =
    PreferenceDataStoreFactory.create(scope = scope) { folder.newFile("test.preferences_pb") }
