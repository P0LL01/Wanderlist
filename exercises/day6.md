# Day 6: A database on the phone (Room)

Goal: a first look at **Room**, the database library of Android. You move the saved list of destinations from one long JSON text into a real table, and you give the user their own data: a **note** for every destination and **trips** with several destinations. On the way you meet tables, DAOs, the four operations (insert, query, update, delete), indexes, embedded objects and the three kinds of relations.

**Start the day** on a new branch from `day6/start` (the commands are in [docs/git-workflow.md](../docs/git-workflow.md)):

```bash
git fetch origin
git checkout -b intern/anna-day6 origin/day6/start
git push -u origin intern/anna-day6
```

`day6/start` is the finished day 5 app with all of today's files already created. **The number of a `TODO` is the number of the exercise below** (`TODO 3b` is step b of exercise 3). Open **View > Tool Windows > TODO** to see them all. The finished result is on `day6/solution`.

The exercises are split into **core** (everyone) and **stretch** (when you are fast). Stretch `TODO`s give fewer hints on purpose.
**Today you only write the data layer.** The new screens (the note, "Add to trip", "Also in ...", "My trips") are finished and already call the repository. Until you fill it in, the buttons do nothing.
Room and KSP are already added to Gradle. The app compiles and runs at every step, except for a moment in exercise 1 between `TODO 1d` and `1e` and in exercises 2 and 4 inside `TODO 2d` and `4d` (you add a parameter and then pass it). If you fall behind, take the step from the solution and go on: `git diff origin/day6/solution -- <file>`.

## Warm-up quiz (5 minutes)

1. Where does the app keep the favourites, the theme and the downloaded list today? In what form?
2. You want to know which countries in the saved list are in "South Asia". What does the app have to do with the JSON text to find out?
3. A `Flow` from DataStore emits again when the data changes. Why is that useful for a screen?

## A database in 5 minutes

A database keeps data in **tables**. A table is like a spreadsheet: every **column** has a name and a type, every **row** is one thing.

```
destinations                                                         regions
iso2 | name    | capital | region                | latitude | ...    name
-----+---------+---------+-----------------------+----------+       ----------------------
GR   | Greece  | Athens  | Europe & Central Asia | 37.98    |       Europe & Central Asia
JP   | Japan   | Tokyo   | East Asia & Pacific   | 35.68    |       East Asia & Pacific
```

| Word | What it is |
|---|---|
| **Primary key** | The column that identifies a row. Only one row can have `GR` |
| **Foreign key** | A column that points to the primary key of another table. `destinations.region` must be a `regions.name`: SQLite refuses anything else |
| **Index** | A sorted copy of one column, with a pointer to each row. Like the index at the back of a book: find "South Asia" without reading every page |
| **SQL** | The language to talk to the database: `SELECT * FROM destinations WHERE region = 'South Asia' ORDER BY name` |
| **SQLite** | The database inside every Android phone. One file per database |

**Room** sits on top of SQLite and turns this into Kotlin:

| Room | What you write | Exercise |
|---|---|---|
| **Entity** | A data class with `@Entity`: one class = one table, one property = one column | 1 |
| **DAO** | An interface with `@Dao`: one function per thing you do with the tables (`@Query`, `@Insert`, `@Update`, `@Delete`, `@Upsert`). Room writes the code | 1 |
| **Database** | An abstract class with `@Database`: lists the entities and hands out the DAOs | 1 |
| **@Embedded** | A small class whose properties become normal columns of the table | 1 |
| **Relation** | A data class (not a table) with `@Embedded` + `@Relation`: rows from two tables in one object | 2, 3, 4 |

Room checks every SQL query **when you build**. A typo in a column name is a red build error, not a crash on the phone.

## What is new in the project

| File | What it is | Exercises |
|---|---|---|
| `gradle/libs.versions.toml`, `app/build.gradle.kts` | Room and KSP (the tool that runs Room's code generator). **Finished** | - |
| `data/local/Entities.kt` | New: the tables. The classes are there, you add the annotations | 1, 2, 3, 4, 6 |
| `data/local/Daos.kt` | New: the DAOs | 1, 2, 3, 4, 5 |
| `data/local/Relations.kt` | New: the classes for one-to-one, one-to-many and many-to-many | 2, 3, 4 |
| `data/local/WanderlistDatabase.kt` | New: the database | 1, 2, 4, 6 |
| `data/local/Stores.kt` | `DestinationsCache` moves from JSON text to the database | 1, 3 |
| `WanderlistApplication.kt` | Creates the database once and passes the DAOs on | 1, 2, 4 |
| `data/TravelRepository.kt` | New: notes, regions and trips for the screens. Every function is empty for now | 2, 3, 4, 5, 6 |
| `model/Trip.kt` | New: the models `Trip` and `Note`. **Finished** | - |
| `ui/detail/MyTravelSection.kt`, `MyTravelViewModel.kt` | New: the note, "Add to trip" and "Also in ..." on the detail screen. **Finished** | - |
| `ui/trips/TripsScreen.kt`, `TripsViewModel.kt` | New: the "My trips" screen (the pin at the top of the list). **Finished** | - |
| `ui/WanderlistApp.kt`, `ui/detail/DestinationDetailScreen.kt`, `ui/list/DestinationListScreen.kt` | Connect the new parts. **Finished** | - |

## Your best friend today: the Database Inspector

Run the app, then open **View > Tool Windows > App Inspection** and the **Database Inspector** tab. Pick the process `com.etraveli.wanderlist.ocean` (or `.sunset`). You see every table of the running app, live:

- Double-click a table to see its rows. Tick **Live updates** and change something in the app: the rows change.
- Click **New Query** (the `SQL` button) to run any SQL, for example `SELECT name, capital FROM destinations WHERE region = 'South Asia'`.
- You can edit a cell or run `UPDATE` and `DELETE` too. The screens that read the table with a `Flow` change at once.

## Core

### 1. The first table (40 minutes)

Since day 3 the downloaded list is saved as **one JSON text** in DataStore. To find one country, the app reads and decodes all of it. Now every destination becomes a **row** in the table `destinations`.

The table has the columns `iso2`, `name`, `capital`, `region`, `latitude` and `longitude`. The two coordinates belong together, so the entity keeps them in a small class `Coordinates`. With `@Embedded` they are still two normal columns in the table: no second table, no JSON.

1. `TODO 1a` in `Entities.kt`: make `DestinationEntity` a table: `@Entity`, `@PrimaryKey`, `@Embedded`.
2. `TODO 1b` in `Daos.kt`: `DestinationDao` with a **query** (`getAll`) and an **upsert** (insert or update) of a list. Read why it is `@Upsert` and not `@Insert(onConflict = REPLACE)`: it matters in exercise 2.
3. `TODO 1c` in `WanderlistDatabase.kt`: the `@Database`, version 1, with a `create()` function.
4. `TODO 1d` in `Stores.kt`: `DestinationsCache` reads and writes with the DAO. The functions `toEntity()` and `toDestination()` are ready at the bottom of `Entities.kt`.
5. `TODO 1e` in `WanderlistApplication.kt`: create the database **once**, and give the DAO to `DestinationsCache`.
6. Build. Then look at what Room wrote for you: switch the Project window to **Project** view and open `app/build/generated/ksp/oceanDebug/kotlin/.../DestinationDao_Impl.kt`. Find your SQL in it.
7. Test:
   - Run the app online. Open the **Database Inspector**: the table `destinations` has about 200 rows. Where are `latitude` and `longitude`?
   - Run `SELECT * FROM destinations WHERE region = 'South Asia'` in a new query.
   - Turn on **airplane mode**, kill the app, start it again: the list comes from the table.

Questions: `getAll()` is a `suspend fun`. What would happen if a database query ran on the main thread (the one that draws the screen)? The Database Inspector also shows the tables `room_master_table` and `android_metadata`. What could Room keep in them?

### 2. Notes: insert, update, delete, and one-to-one (30 minutes)

Every destination can have **one** note of yours ("Tram 28 early in the morning"). One destination, at most one note: a **one-to-one** relation.
The trick: the primary key of the note **is** the `iso2` of its destination. A second note for "PT" would have the same primary key, so SQLite refuses it.

1. `TODO 2a` in `Entities.kt`: `NoteEntity` becomes the table `notes`, with a foreign key to `destinations` and `onDelete = CASCADE`. Add it to the `@Database` and **raise the version to 2**: you changed the tables.
2. `TODO 2b` in `Daos.kt`: `NoteDao` with `get`, `@Insert`, `@Update` and `@Delete`.
3. `TODO 2c`: `DestinationWithNote` in `Relations.kt` (`@Embedded` + `@Relation`), and `observeWithNote` in `DestinationDao`: a `Flow`, with `@Transaction`.
4. `TODO 2d`: `noteDao()` in the database. Then in `TravelRepository.kt`: give it the DAOs (and pass them in `WanderlistApplication.kt`), and fill in `observeNote`, `saveNote` and `deleteNote`. `saveNote` decides: **insert** (no note yet), **update** (there is one) or **delete** (the text is empty).
5. Test:
   - Open a destination, "Add note", save. Edit it, save. Delete it. After each step look at the table `notes` in the Database Inspector.
   - Write a note, then in the Database Inspector run `UPDATE notes SET text = 'Changed by SQL'`. Look at the phone. Who told the screen?
   - Write a note and pull the list to refresh. The note is still there. With `@Insert(onConflict = REPLACE)` in `TODO 1b` it would be gone. Why?

Questions: `saveNote` first reads the note to choose between insert and update. Which annotation does both in one call? Why did raising the version **delete** the destinations? (Look at `fallbackToDestructiveMigration` in `WanderlistDatabase.kt`.)

### 3. Regions: an index, and one-to-many (25 minutes)

The region "Europe & Central Asia" is written in about 50 rows. Now regions get their own table, and `destinations.region` becomes a **foreign key** to it. One region has **many** destinations (**one-to-many**); seen from the other side, many destinations have one region (**many-to-one**).

1. `TODO 3a` in `Entities.kt`: `RegionEntity` becomes the table `regions`. `DestinationEntity` gets a foreign key and an index on `name`. **Build** and read the warning about `region` in the Build window. Then add the index on `region` too. Add `RegionEntity` to the `@Database` and **raise the version to 3**.
2. `TODO 3b`: `upsertRegions` and `saveAll` (a `@Transaction`) in `DestinationDao`; `DestinationsCache.write` saves the regions too.
3. `TODO 3c`: `RegionWithDestinations` in `Relations.kt`, `observeRegion` in `DestinationDao`, and `observeRegion` in `TravelRepository`.
4. Test:
   - The detail screen shows "Also in Europe & Central Asia" with the flags of the other countries. Tap one.
   - Is the index used? In a new query in the Database Inspector, run both:
     ```sql
     EXPLAIN QUERY PLAN SELECT * FROM destinations WHERE region = 'South Asia'
     EXPLAIN QUERY PLAN SELECT * FROM destinations WHERE capital = 'Rabat'
     ```
     `SEARCH ... USING INDEX` reads only the matching rows, `SCAN` reads every row.
   - Try it: in `saveAll`, swap the two lines so the destinations are saved before their regions. Delete the app's data (long-press the app icon, **App info > Storage > Clear storage**) and run it. What does the screen show? To see the real error, add `Log.e("Wanderlist", "save failed", e)` in the `catch` of `getDestinations()` in `AppDestinationRepository.kt` and look in **Logcat**. Then swap the lines back.

Questions: an index makes reading faster. What does it cost? (Think of what must happen on every insert.) Why do we not put an index on every column?

### 4. Trips: many-to-many (35 minutes)

A trip ("Summer 2027") has **many** destinations, and a destination can be in **many** trips. That is **many-to-many**. No column in `trips` or in `destinations` can hold it, so a third table, `trip_destinations`, holds the pairs:

```
trips                          trip_destinations             destinations
id | name         | ...        trip_id | destination_iso2     iso2 | name
---+--------------+            --------+-----------------     -----+---------
1  | Summer 2027  |            1       | GR                   GR   | Greece
2  | Weekend away |            1       | PT                   PT   | Portugal
                               2       | GR
```

1. `TODO 4a` in `Entities.kt`: `TripEntity` (an id that SQLite generates) and the junction table `TripDestinationCrossRef` (two foreign keys, a primary key made of both columns, an index). Add both to the `@Database` and **raise the version to 4**.
2. `TODO 4b`: `TripWithDestinations` in `Relations.kt`, with `associateBy = Junction(...)`, and `toTrip()` in `Entities.kt`.
3. `TODO 4c` in `Daos.kt`: `TripDao`. All four operations: query (`observeAll`), insert, update, delete, plus adding and removing a destination.
4. `TODO 4d`: `tripDao()` in the database, the DAO in `TravelRepository`, and the trip functions there.
5. Test:
   - Tap the pin at the top of the list: "My trips". Create two trips, rename one.
   - Open Greece, "Add to trip", tick both trips. Go to "My trips": the flag is in both. Tap a flag.
   - In the Database Inspector, look at `trip_destinations`. Delete a trip in the app: what happens to its rows there? And to the destinations?

Questions: why is the primary key of `trip_destinations` the pair of both columns, and not a separate id? `addDestination` uses `OnConflictStrategy.IGNORE`: when would there be a conflict?

## Stretch

### 5. Delete all trips

`TODO 5`: "My trips" has a "Delete all" button. Write the DAO function with one `@Query` (yes, `@Query` can change data too), and call it from the repository. Before you press it, count the rows of `trip_destinations` in the Database Inspector. And after?

### 6. A migration: keep the notes

Every time you raised the version today, `fallbackToDestructiveMigration` deleted all tables. That is fine for a list we can download again, but the notes and trips are **only** on the phone.
Add a column: notes remember when they were written, and the note card shows "Edited 26 Nov 2026, 14:05" (the card is ready: it shows it when `updatedAtMillis` is not null).

`TODO 6` in `Entities.kt`, `WanderlistDatabase.kt` and `TravelRepository.kt`: the column `updated_at` with a default value, the version **5**, and a `Migration(4, 5)` that runs `ALTER TABLE` on the old file. (Not on version 4? Use your own number and the one after it.)

Test: write a note **before** you change the code. After the change, run the app: the note must still be there. Old notes have no time (0), new and edited notes have one.

## Wrap-up

- Show your neighbour a trip with three destinations, and the table `trip_destinations` behind it in the Database Inspector.
- Commit and push: `git add -A && git commit -m "Day 6: Room database with notes, regions and trips" && git push`.

## Discussion questions

1. DataStore or Room: which one for the theme, the favourites, the downloaded list, the notes? Why?
2. The `Flow` from a DAO emits again when **any** row of the tables it reads changes. When could that be too often?
3. Our database has the destinations (a copy of the server) and the trips (only on the phone). What changes if the user gets a new phone?
4. The old JSON text is still in the DataStore file, nobody reads it any more. How would you remove it?
5. Favourites are still a `Set<String>` in DataStore. What would be better if they were a table? What would be worse?

## Where to go next

| Topic | Why |
|---|---|
| `@TypeConverter` | Store types SQLite does not know, such as `Instant` or an `enum` |
| `exportSchema = true` and `@AutoMigration` | Room writes a JSON file per version and generates simple migrations for you |
| Testing migrations | `MigrationTestHelper` opens an old version and checks your migration |
| Search with SQL | `WHERE name LIKE '%' || :query || '%'`. Does it use the index? Try `EXPLAIN QUERY PLAN` |
| FTS (full-text search) | `@Fts4` tables: fast search in long texts, such as notes |
| Paging 3 | Lists with thousands of rows: load them page by page from a `PagingSource` |
| Hilt | Creates the database and the DAOs for you instead of `AppContainer` |
