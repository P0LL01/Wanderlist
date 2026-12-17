package com.etraveli.wanderlist.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * The database: one file ("wanderlist.db") with all our tables. It lists every entity (= table) and
 * hands out the DAOs. Room generates the class that implements it (WanderlistDatabase_Impl).
 *
 * `version`: raise it by one EVERY time you change a table (add an entity, a column, an index ...).
 * Room stores the version in the file. When the app opens an older file it needs a Migration that
 * changes the old tables into the new ones.
 */
@Database(
    entities = [
        RegionEntity::class,
        DestinationEntity::class,
        NoteEntity::class,
        TripEntity::class,
        TripDestinationCrossRef::class,
    ],
    version = 5,
    exportSchema = false, // true + a folder = a JSON file per version, useful to review and test migrations
)
abstract class WanderlistDatabase : RoomDatabase() {
    abstract fun destinationDao(): DestinationDao
    abstract fun noteDao(): NoteDao
    abstract fun tripDao(): TripDao

    companion object {
        /** Opening a database is slow: create it ONCE, in AppContainer. */
        fun create(context: Context): WanderlistDatabase =
            Room.databaseBuilder(context, WanderlistDatabase::class.java, "wanderlist.db")
                .addMigrations(MIGRATION_4_5)
                // No migration from the old version? Delete all tables and start empty. Fine while we
                // build the app today, NOT in a real app: the users would lose their notes and trips.
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}

/** Version 4 to 5: notes remember when they were written. Plain SQL, run once, on the old file. */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE notes ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0")
    }
}
