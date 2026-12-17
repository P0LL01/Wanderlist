package com.etraveli.wanderlist.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/*
 * DAO = Data Access Object: an interface with one function per thing we do with the tables.
 * We only write the function and an annotation; Room generates the code (at build time, with KSP)
 * and checks every SQL query against the tables. A typo in a column name is a BUILD error, not a crash.
 *
 *   suspend fun    runs once, in the background, and returns the result
 *   fun ...: Flow  emits the result now, and again every time the tables it reads change
 */

@Dao
interface DestinationDao {

    @Query("SELECT * FROM destinations ORDER BY name")
    suspend fun getAll(): List<DestinationEntity>

    /**
     * Upsert = update the row if the primary key is already there, insert it if not.
     * Not @Insert(onConflict = REPLACE): REPLACE deletes the old row and inserts a new one,
     * and the delete would CASCADE to the notes and trips of that destination.
     */
    @Upsert
    suspend fun upsertDestinations(destinations: List<DestinationEntity>)

    @Upsert
    suspend fun upsertRegions(regions: List<RegionEntity>)

    /**
     * A transaction: all or nothing. The regions must be there before the destinations that point to
     * them (foreign key), and nobody sees the tables half-written.
     */
    @Transaction
    suspend fun saveAll(regions: List<RegionEntity>, destinations: List<DestinationEntity>) {
        upsertRegions(regions)
        upsertDestinations(destinations)
    }

    /** One-to-one: the destination and its note (null if there is no such destination). */
    @Transaction
    @Query("SELECT * FROM destinations WHERE iso2 = :iso2")
    fun observeWithNote(iso2: String): Flow<DestinationWithNote?>

    /** One-to-many: the region and all its destinations. `:name` is the parameter of the function. */
    @Transaction
    @Query("SELECT * FROM regions WHERE name = :name")
    fun observeRegion(name: String): Flow<RegionWithDestinations?>
}

@Dao
interface NoteDao {

    @Query("SELECT * FROM notes WHERE destination_iso2 = :iso2")
    suspend fun get(iso2: String): NoteEntity?

    /** A new row. Fails if a note for this destination is already there (same primary key). */
    @Insert
    suspend fun insert(note: NoteEntity)

    /** Finds the row with the same primary key and overwrites its other columns. */
    @Update
    suspend fun update(note: NoteEntity)

    /** Finds the row with the same primary key and deletes it. */
    @Delete
    suspend fun delete(note: NoteEntity)
}

@Dao
interface TripDao {

    /** Many-to-many: every trip with its destinations, the newest trip first. */
    @Transaction
    @Query("SELECT * FROM trips ORDER BY created_at DESC")
    fun observeAll(): Flow<List<TripWithDestinations>>

    /** The ids of the trips that contain this destination. Uses the index on destination_iso2. */
    @Query("SELECT trip_id FROM trip_destinations WHERE destination_iso2 = :iso2")
    fun observeTripIdsWith(iso2: String): Flow<List<Long>>

    /** Returns the id SQLite generated for the new row. */
    @Insert
    suspend fun insert(trip: TripEntity): Long

    @Update
    suspend fun update(trip: TripEntity)

    /** Its rows in trip_destinations are deleted too (CASCADE). The destinations stay. */
    @Delete
    suspend fun delete(trip: TripEntity)

    /** IGNORE: if the pair is already there, do nothing instead of failing. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addDestination(crossRef: TripDestinationCrossRef)

    @Delete
    suspend fun removeDestination(crossRef: TripDestinationCrossRef)

    /** @Query can also change data. Every row of trips, and by CASCADE every row of trip_destinations. */
    @Query("DELETE FROM trips")
    suspend fun deleteAll()
}
