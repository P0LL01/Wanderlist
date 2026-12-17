package com.etraveli.wanderlist.data.local

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

/*
 * Relations: classes that are NOT tables. A DAO query fills them with rows from two (or three) tables.
 *
 *   @Embedded   the "parent" row, the one the query selects
 *   @Relation   the rows of another table that belong to it:
 *               parentColumn = the column in the parent, entityColumn = the column in the other table
 *               with the same value.
 *
 * Room runs a second query for the @Relation, so the DAO function needs @Transaction:
 * both queries then see the same data.
 */

/** One-to-one: a destination and its note. `NoteEntity?`: a destination may have no note. */
data class DestinationWithNote(
    @Embedded val destination: DestinationEntity,
    @Relation(parentColumn = "iso2", entityColumn = "destination_iso2")
    val note: NoteEntity?,
)

/** One-to-many: a region and all destinations whose `region` column is its name. */
data class RegionWithDestinations(
    @Embedded val region: RegionEntity,
    @Relation(parentColumn = "name", entityColumn = "region")
    val destinations: List<DestinationEntity>,
)

/**
 * Many-to-many: a trip and its destinations. There is no column in `destinations` that points to a
 * trip, so Room goes through the junction table: trips.id = trip_destinations.trip_id, then
 * trip_destinations.destination_iso2 = destinations.iso2.
 */
data class TripWithDestinations(
    @Embedded val trip: TripEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "iso2",
        associateBy = Junction(
            value = TripDestinationCrossRef::class,
            parentColumn = "trip_id",
            entityColumn = "destination_iso2",
        ),
    )
    val destinations: List<DestinationEntity>,
)
