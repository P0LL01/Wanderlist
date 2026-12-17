package com.etraveli.wanderlist.data.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.etraveli.wanderlist.model.Destination
import com.etraveli.wanderlist.model.Note
import com.etraveli.wanderlist.model.Trip

/*
 * Entity = one class per TABLE. Each property is a COLUMN, each object is a ROW.
 * Like the DTOs of day 3 mirror the JSON, entities mirror the tables. The rest of the app keeps using
 * the clean models (Destination, Note, Trip): the functions at the bottom convert between the two.
 */

/**
 * Two numbers that belong together. Not a table: @Embedded copies its properties into the table of
 * the entity that uses it, as two normal columns (latitude, longitude).
 */
data class Coordinates(
    val latitude: Double,
    val longitude: Double,
)

/** A region, such as "South Asia". One region has MANY destinations (one-to-many). */
@Entity(tableName = "regions")
data class RegionEntity(
    @PrimaryKey val name: String,
)

/**
 * One row per country. The primary key identifies a row: there is only one "GR".
 *
 * `region` is a FOREIGN KEY: it must be the name of a row in `regions`. Many destinations point to
 * the same region (many-to-one). SQLite refuses a destination whose region does not exist.
 *
 * An INDEX is a sorted list of one column, with a pointer to each row, like the index at the back of
 * a book. "WHERE region = ..." and "ORDER BY name" read the index instead of every row.
 * Room warns when a foreign key column has no index: delete Index("region") and build to see it.
 */
@Entity(
    tableName = "destinations",
    foreignKeys = [
        ForeignKey(
            entity = RegionEntity::class,
            parentColumns = ["name"],
            childColumns = ["region"],
        ),
    ],
    indices = [Index("region"), Index("name")],
)
data class DestinationEntity(
    @PrimaryKey val iso2: String,
    val name: String,
    val capital: String,
    val region: String,
    @Embedded val coordinates: Coordinates,
)

/**
 * Your own note about a destination. One destination has at most ONE note (one-to-one):
 * the primary key of the note IS the iso2 of its destination, so there cannot be two.
 * onDelete = CASCADE: if the destination row is deleted, its note is deleted with it.
 */
@Entity(
    tableName = "notes",
    foreignKeys = [
        ForeignKey(
            entity = DestinationEntity::class,
            parentColumns = ["iso2"],
            childColumns = ["destination_iso2"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class NoteEntity(
    // @ColumnInfo: the name of the column in the table (SQL usually uses snake_case)
    @PrimaryKey @ColumnInfo(name = "destination_iso2") val destinationIso2: String,
    val text: String,
    // Added in version 5 by MIGRATION_4_5. Old notes get the default value 0 = "not known".
    @ColumnInfo(name = "updated_at", defaultValue = "0") val updatedAt: Long,
)

/** A trip you plan, such as "Summer 2027". autoGenerate: SQLite picks the id (1, 2, 3, ...). */
@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

/**
 * A trip has MANY destinations and a destination can be in MANY trips (many-to-many).
 * Neither table can hold that in one column, so a third table holds the pairs: one row = "this
 * destination is in this trip". This is a junction table (or cross-reference table).
 *
 * The primary key is the PAIR, so the same destination cannot be in the same trip twice.
 * It also works as an index for "WHERE trip_id = ...", because trip_id comes first.
 * "WHERE destination_iso2 = ..." needs its own index.
 */
@Entity(
    tableName = "trip_destinations",
    primaryKeys = ["trip_id", "destination_iso2"],
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["trip_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = DestinationEntity::class,
            parentColumns = ["iso2"],
            childColumns = ["destination_iso2"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("destination_iso2")],
)
data class TripDestinationCrossRef(
    @ColumnInfo(name = "trip_id") val tripId: Long,
    @ColumnInfo(name = "destination_iso2") val destinationIso2: String,
)

// Converting between the tables and the models of the app

fun Destination.toEntity() = DestinationEntity(
    iso2 = iso2,
    name = name,
    capital = capital,
    region = region,
    coordinates = Coordinates(latitude, longitude),
)

fun DestinationEntity.toDestination() = Destination(
    iso2 = iso2,
    name = name,
    capital = capital,
    region = region,
    latitude = coordinates.latitude,
    longitude = coordinates.longitude,
)

fun NoteEntity.toNote() = Note(text = text, updatedAtMillis = updatedAt.takeIf { it > 0 })

fun TripWithDestinations.toTrip() = Trip(
    id = trip.id,
    name = trip.name,
    createdAtMillis = trip.createdAt,
    destinations = destinations.map { it.toDestination() }.sortedBy { it.name },
)
