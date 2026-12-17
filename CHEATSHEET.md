# Cheat sheet

Stuck? Go through this list **in order**:

1. Read the error message. The **first** red line (`e: ...`) is usually the real problem, and it names the file and line.
2. Look for the topic below.
3. Compare with today's solution branch (use the day number): `git diff origin/day2/solution -- <file>` (run `git fetch origin` first) or look at the file with `git show origin/day2/solution:<path>`.
4. Ask a neighbour (2 minutes), then the instructor.

---

## Kotlin

### Variables and types

```kotlin
val title = "Dune"           // val = cannot be reassigned (use this by default)
var pagesRead = 0            // var = can change
pagesRead = pagesRead + 50
val copiesSold: Int = 20_000_000   // type written out (usually Kotlin finds it)
val pi: Double = 3.14        // Int, Long, Double, Boolean, String, Char
```

### Strings

```kotlin
val text = "Reading $title"              // template
val text2 = "Twice: ${pagesRead * 2}"    // template with an expression
val lines = """
    several
    lines
""".trimIndent()
```

### Null safety

```kotlin
var subtitle: String? = null     // ? = may be null
subtitle.length                  // ERROR: it might be null
subtitle?.length                 // null if subtitle is null, else the length
subtitle ?: "No subtitle"        // elvis: default if null
subtitle!!.length                // crash if null. Avoid!
if (subtitle != null) { subtitle.length }   // smart cast: works inside the if
subtitle?.let { println(it) }    // run only when not null
```

### Functions

```kotlin
fun add(a: Int, b: Int): Int {
    return a + b
}
fun add2(a: Int, b: Int) = a + b                 // single expression
fun hoursToRead(pages: Int, perHour: Int = 40) = pages / perHour
hoursToRead(412)                                 // default value
hoursToRead(perHour = 60, pages = 412)           // named arguments
```

### if, when, loops

```kotlin
val label = if (pages > 400) "long" else "short"        // if is an expression

val text = when (rating) {
    0 -> "not rated"
    1, 2 -> "meh"
    in 3..4 -> "good"
    else -> "great"
}

val size = when {                   // when without an argument: a list of conditions
    pages < 100 -> "thin"
    else -> "normal"
}

for (i in 1..5) println(i)          // 1 2 3 4 5
for (i in 0 until 5) println(i)     // 0 1 2 3 4
for (item in list) println(item)
repeat(3) { println("hi") }
```

### Collections and lambdas

```kotlin
val titles = listOf("Dune", "Emma", "Ulysses")          // read-only list
val mutable = mutableListOf("a", "b"); mutable.add("c")  // changeable list
val pages = mapOf("Dune" to 412, "Emma" to 474)
val set = setOf(1, 2, 3)

titles.size
titles.first(); titles.last(); titles.getOrNull(10)      // getOrNull: null instead of a crash
titles.filter { it.startsWith("E") }                     // keep matching items
titles.count { it.length > 4 }                           // how many match
titles.map { it.uppercase() }                            // transform every item
titles.sorted(); titles.sortedBy { it.length }           // sort
titles.any { it == "Emma" }; titles.all { it.isNotEmpty() }
titles.firstOrNull { it.length > 4 }
titles.forEach { println(it) }
titles.mapNotNull { if (it.length > 4) it.length else null }
titles.groupBy { it.first() }                            // Map<Char, List<String>>
titles.joinToString(", ")
```

`it` is the default name for the single parameter of a lambda. You can name it:
`titles.filter { title -> title.length > 4 }`.

### Classes

```kotlin
data class Book(val title: String, val author: String)   // equals, toString, copy for free
val b = Book("Dune", "Frank Herbert")
val b2 = b.copy(author = "F. Herbert")         // copy with one change
val (title, author) = b                        // destructuring

class Counter {
    var count = 0
        private set                            // can only be changed inside the class
    fun increment() { count++ }
}

sealed interface Result {                      // a fixed set of possibilities
    data object Loading : Result
    data class Success(val data: String) : Result
    data class Failure(val message: String) : Result
}

fun show(r: Result) = when (r) {               // the compiler checks you covered all cases
    Result.Loading -> "..."
    is Result.Success -> r.data
    is Result.Failure -> r.message
}

enum class Genre { NOVEL, POETRY }
object Settings { const val MAX = 10 }         // a single instance (singleton)
```

### Extension and higher-order functions

```kotlin
fun String.shout() = this.uppercase() + "!"    // adds a function to an existing class
"hi".shout()

fun repeatTwice(action: () -> Unit) { action(); action() }
repeatTwice { println("hello") }
```

---

## Android basics

| Term | What it is |
|---|---|
| Activity | One window of the app. `MainActivity` is the entry point |
| Composable | A function that describes a piece of UI. Name starts with a capital letter |
| Manifest | `AndroidManifest.xml`: app name, permissions (such as INTERNET), the start activity |
| Gradle | The build system. `app/build.gradle.kts` lists the libraries |
| Emulator | A virtual phone on your laptop |
| Logcat | Window in Android Studio that shows the app's log messages and crashes |
| dp / sp | Size units. dp for sizes and padding, sp for text |

Log something: `Log.d("MyTag", "value is $value")`, then filter Logcat by `MyTag`.

---

## Jetpack Compose

### Basic pieces

```kotlin
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name", style = MaterialTheme.typography.headlineMedium, modifier = modifier)
}

Column { Text("a"); Text("b") }        // top to bottom
Row { Text("a"); Text("b") }           // left to right
Box { Text("on top of each other") }
Spacer(Modifier.height(16.dp))
Button(onClick = { /* do something */ }) { Text("Click") }
Icon(Icons.Filled.Star, contentDescription = "Rating")
```

### Modifier (size, padding, click ...). The order matters!

```kotlin
Modifier
    .fillMaxWidth()          // full width
    .padding(16.dp)          // space INSIDE the border of what comes before
    .background(Color.Red)   // padding before background = red area is smaller
    .size(48.dp)
    .clickable { }
```

`padding(16.dp).background(...)` and `background(...).padding(16.dp)` look different. Try both!

### Arrangement and alignment

```kotlin
Column(
    verticalArrangement = Arrangement.spacedBy(8.dp),       // spacing between children
    horizontalAlignment = Alignment.CenterHorizontally,
)
Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween)
Modifier.weight(1f)   // inside a Row/Column: take the remaining space
```

### State

```kotlin
var count by remember { mutableStateOf(0) }       // Compose redraws when it changes
Button(onClick = { count++ }) { Text("Clicked $count times") }

var text by rememberSaveable { mutableStateOf("") }   // also survives rotation
```

Needs `import androidx.compose.runtime.getValue` and `setValue` for the `by` syntax.

**State hoisting**: a composable does not own the state. It gets the value and an event lambda:

```kotlin
@Composable
fun ReadCheckbox(isRead: Boolean, onToggle: () -> Unit) {
    Checkbox(checked = isRead, onCheckedChange = { onToggle() })
}
```

Rule of thumb: **state flows down, events flow up.**

### Lists

```kotlin
LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
) {
    items(books, key = { it.title }) { book ->
        Text(book.title)
    }
}
```

Never use `Column` + `forEach` for long lists. `LazyColumn` only draws what is visible.

### Preview

```kotlin
@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WanderlistTheme { Greeting("Android") }
}
```

### ViewModel + StateFlow

```kotlin
class MyViewModel : ViewModel() {
    private val _state = MutableStateFlow(MyUiState())
    val state: StateFlow<MyUiState> = _state.asStateFlow()

    fun onQueryChange(q: String) {
        _state.update { it.copy(query = q) }      // never change the old object, make a new one
    }
}

// in a composable:
val state by viewModel.state.collectAsStateWithLifecycle()
```

### Navigation

Each screen is a type, so the compiler checks every route and argument. Needs the serialization plugin.

```kotlin
@Serializable object ShelfRoute
@Serializable data class BookRoute(val id: Int)

val navController = rememberNavController()
NavHost(navController, startDestination = ShelfRoute) {
    composable<ShelfRoute> {
        Button(onClick = { navController.navigate(BookRoute(42)) }) { Text("Open book 42") }
    }
    composable<BookRoute> { entry ->
        val id = entry.toRoute<BookRoute>().id
        Button(onClick = { navController.popBackStack() }) { Text("Back from book $id") }
    }
}
```

---

## Coroutines and networking (day 3)

```kotlin
viewModelScope.launch {                 // start work in the background, cancelled with the ViewModel
    val result = repository.load()      // suspend function: waits without blocking the screen
    _state.update { it.copy(data = result) }
}

suspend fun load(): List<Item> { ... }  // can only be called from a coroutine or another suspend fun

try {
    ...
} catch (e: CancellationException) {
    throw e                              // always rethrow this one
} catch (e: Exception) {
    // show an error
}
```

### Ktor + JSON

```kotlin
@Serializable
data class WeatherDto(@SerialName("weather_code") val weatherCode: Int)

val dto: WeatherDto = client.get("https://example.com/api") {
    parameter("latitude", 59.3)          // adds ?latitude=59.3
}.body()
```

### Image from the internet (Coil)

```kotlin
AsyncImage(model = "https://covers.openlibrary.org/b/id/8739161-M.jpg", contentDescription = "Book cover")
```

### DataStore (saved settings)

```kotlin
private val key = stringPreferencesKey("last_query")
val lastQuery: Flow<String> = dataStore.data.map { it[key] ?: "" }   // read
dataStore.edit { prefs -> prefs[key] = query }                       // write (suspend)
// Other key types: intPreferencesKey, booleanPreferencesKey, stringSetPreferencesKey (a Set<String>)
```

---

## Resources, animation and events (day 4)

### Texts in strings.xml

```xml
<!-- res/values/strings.xml (default)          res/values-el/strings.xml (Greek) -->
<string name="book_title">Title: %1$s</string>   <string name="book_title">Τίτλος: %1$s</string>
```

```kotlin
Text(stringResource(R.string.book_title, book.title))           // in a composable
val resources = LocalResources.current                           // in a composable, for a lambda that is not @Composable:
resources.getString(R.string.book_title, book.title)             //   e.g. inside LaunchedEffect
data class Error(@param:StringRes val messageRes: Int)           // a ViewModel passes the id, not the text
@Preview(locale = "el")                                          // preview in Greek
```

### Animate a value

```kotlin
val background by animateColorAsState(
    targetValue = if (isRead) Color.Green else Color.Gray,       // change the target, Compose animates
    animationSpec = tween(durationMillis = 300),                  // or spring(dampingRatio = Spring.DampingRatioMediumBouncy)
    label = "bookBackground",
)
val size by animateDpAsState(if (isOpen) 200.dp else 80.dp, label = "bookSize")   // also Float, Int, ...
```

### One-time events (Toast)

```kotlin
// ViewModel
private val _bookSaved = Channel<String>(Channel.BUFFERED)
val bookSaved: Flow<String> = _bookSaved.receiveAsFlow()
viewModelScope.launch { _bookSaved.send(book.title) }

// Composable
val context = LocalContext.current
LaunchedEffect(viewModel) {
    viewModel.bookSaved.collect { title -> Toast.makeText(context, title, Toast.LENGTH_SHORT).show() }
}
```

---

## Time, FAB, dialogs, refresh and flavors (day 5)

### Dates and times (java.time)

```kotlin
val now: Long = System.currentTimeMillis()          // milliseconds since 1 January 1970 (UTC): save this, not text
val text = DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)    // or ofLocalizedDateTime(dateStyle, timeStyle)
    .withLocale(Locale.forLanguageTag("el"))
    .format(Instant.ofEpochMilli(book.borrowedAt).atZone(ZoneId.systemDefault()))   // "18 Νοεμβρίου 2026"
val locale = LocalConfiguration.current.locales[0]  // in a composable: the language of the phone
```

### Floating action button

```kotlin
Scaffold(
    floatingActionButton = {
        FloatingActionButton(onClick = onAddBook) { Icon(Icons.Filled.Add, contentDescription = "Add book") }
        // or ExtendedFloatingActionButton(onClick = ..., icon = { Icon(...) }, text = { Text("Add book") })
    },
) { innerPadding -> ... }
```

### Dialog

```kotlin
// The dialog is state: it is shown while selectedBook is not null
selectedBook?.let { book ->
    AlertDialog(
        onDismissRequest = onClose,                  // tap outside, or Back
        title = { Text(book.title) },
        text = { Text(book.author) },
        confirmButton = { TextButton(onClick = onBorrow) { Text("Borrow") } },
        dismissButton = { TextButton(onClick = onClose) { Text("Cancel") } },
    )
}
```

### Pull to refresh

```kotlin
PullToRefreshBox(isRefreshing = state.isRefreshing, onRefresh = onRefresh) {   // @OptIn(ExperimentalMaterial3Api::class)
    LazyColumn { ... }                               // the content must scroll
}

try { ... } catch (e: Exception) { ... } finally { isLoading = false }        // finally runs in every case
```

### Product flavors

```kotlin
// app/build.gradle.kts, inside android { }
flavorDimensions += "library"
productFlavors {
    create("city") { dimension = "library"; applicationIdSuffix = ".city" }
    create("school") { dimension = "library"; applicationIdSuffix = ".school" }
}
```

| Folder | What happens |
|---|---|
| `src/main/res/values/strings.xml` | The default for every flavor |
| `src/school/res/values/strings.xml` | Replaces the strings with the same name, only in `school` |
| `src/school/res/values-el/strings.xml` | The Greek texts of `school`. Flavor and language work together |
| `src/school/java/...` | Code only in `school`. **Not** also in `src/main`: that is a "duplicate class" |

Pick the flavor to run in **View > Tool Windows > Build Variants** (`cityDebug`, `schoolDebug`, ...).

## Room: a database on the phone (day 6)

### Entity = a table

```kotlin
data class Price(val amount: Double, val currency: String)        // not a table: @Embedded makes it 2 columns

@Entity(
    tableName = "books",
    foreignKeys = [ForeignKey(entity = AuthorEntity::class, parentColumns = ["id"], childColumns = ["author_id"])],
    indices = [Index("author_id"), Index("title")],                // fast WHERE / ORDER BY on these columns
)
data class BookEntity(
    @PrimaryKey val isbn: String,                                  // identifies the row
    val title: String,
    @ColumnInfo(name = "author_id") val authorId: Long,            // the name of the column in SQL
    @Embedded val price: Price,                                    // columns: amount, currency
)

@Entity(tableName = "authors")
data class AuthorEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String)  // SQLite picks the id
```

### DAO = what you do with the tables

```kotlin
@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY title")
    fun observeAll(): Flow<List<BookEntity>>                 // emits again on every change of "books"

    @Query("SELECT * FROM books WHERE isbn = :isbn")         // :isbn = the parameter
    suspend fun get(isbn: String): BookEntity?               // suspend = once, in the background

    @Insert suspend fun insert(book: BookEntity)             // fails if the primary key exists
    @Insert suspend fun insertAuthor(author: AuthorEntity): Long   // returns the generated id
    @Update suspend fun update(book: BookEntity)             // the row with the same primary key
    @Delete suspend fun delete(book: BookEntity)             // the row with the same primary key
    @Upsert suspend fun upsert(books: List<BookEntity>)      // update if it exists, insert if not
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertIfNew(book: BookEntity)

    @Query("DELETE FROM books WHERE author_id = :authorId")  // @Query can change data too
    suspend fun deleteByAuthor(authorId: Long)

    @Query("DELETE FROM books")
    suspend fun deleteAll()

    @Transaction                                             // all or nothing
    suspend fun replaceAll(books: List<BookEntity>) { deleteAll(); upsert(books) }
}
```

`@Insert(onConflict = REPLACE)` **deletes** the old row and inserts a new one: rows in other tables with `onDelete = CASCADE` go with it. Use `@Upsert` to update.

### Database

```kotlin
@Database(entities = [BookEntity::class, AuthorEntity::class], version = 1, exportSchema = false)
abstract class LibraryDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
}

val db = Room.databaseBuilder(context, LibraryDatabase::class.java, "library.db")   // ONCE per app
    .fallbackToDestructiveMigration(dropAllTables = true)  // no migration? start empty (only while developing!)
    .build()
```

Changed a table (entity, column, index)? **Raise `version`**. Otherwise: `Room cannot verify the data integrity`.

### Relations (classes that are not tables)

```kotlin
data class AuthorWithBooks(                                  // one-to-many (one-to-one: a nullable single object)
    @Embedded val author: AuthorEntity,
    @Relation(parentColumn = "id", entityColumn = "author_id")
    val books: List<BookEntity>,
)

@Entity(tableName = "shelf_books", primaryKeys = ["shelf_id", "isbn"], indices = [Index("isbn")])
data class ShelfBookCrossRef(@ColumnInfo(name = "shelf_id") val shelfId: Long, val isbn: String)

data class ShelfWithBooks(                                   // many-to-many: through a junction table
    @Embedded val shelf: ShelfEntity,
    @Relation(
        parentColumn = "id", entityColumn = "isbn",
        associateBy = Junction(ShelfBookCrossRef::class, parentColumn = "shelf_id", entityColumn = "isbn"),
    )
    val books: List<BookEntity>,
)

// in the DAO: a relation runs two queries, so @Transaction
@Transaction @Query("SELECT * FROM authors") fun observeAuthorsWithBooks(): Flow<List<AuthorWithBooks>>
```

### Migration

```kotlin
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE books ADD COLUMN pages INTEGER NOT NULL DEFAULT 0")
    }
}
Room.databaseBuilder(...).addMigrations(MIGRATION_1_2).build()
// the entity: @ColumnInfo(defaultValue = "0") val pages: Int   (the same default as in the SQL)
```

### Look inside: the Database Inspector

**View > Tool Windows > App Inspection > Database Inspector**, pick the app's process. Double-click a table, tick **Live updates**, or run SQL in **New Query**:

```sql
SELECT title FROM books WHERE author_id = 3 ORDER BY title
EXPLAIN QUERY PLAN SELECT * FROM books WHERE title = 'Dune'   -- SEARCH ... USING INDEX = fast, SCAN = every row
```

---

## Testing (day 7)

### Which test, where, how fast

| Kind | Folder | Runs on | Needs | Speed | Use it for |
|---|---|---|---|---|---|
| Local unit test | `src/test` | your computer (JVM) | JUnit | milliseconds | Logic: functions, mapping, ViewModels (with fakes) |
| Instrumented test | `src/androidTest` | phone or emulator | AndroidX Test | seconds | Things that need Android: a real SQLite database (Room) |
| UI test (Compose) | `src/androidTest` | phone or emulator | `createComposeRule()` | seconds | One screen or one composable: texts, clicks, states |
| End-to-end test | `src/androidTest` | phone or emulator | `createAndroidComposeRule<MainActivity>()` | many seconds | The one or two most important paths, with everything real |

Many fast tests at the bottom, few slow ones at the top. Run one test: click the green arrow next to it. Run a file or folder: right-click it, **Run Tests in ...**. Coverage: right-click, **Run ... with Coverage**.

### A test: Given, When, Then

```kotlin
class BookTest {
    @Test
    fun `given a book, when describing it, then it lists title and author`() {   // the name tells the story
        // Given: the starting situation
        val book = Book("Dune", "Frank Herbert", 412)
        // When: the one thing we test
        val text = book.describe()
        // Then: what must be true afterwards
        assertEquals("Dune by Frank Herbert", text)          // (expected, actual)
    }
}
```

```kotlin
assertEquals(expected, actual)           assertEquals(0.5, actual, 0.001)   // Double: needs a delta
assertTrue(condition)                    assertFalse(condition)
assertNull(value)                        assertNotNull(value)
@Test(expected = IllegalStateException::class) fun fails() { ... }          // passes when it throws
@Before fun setUp() { ... }              // runs before every test: a fresh start each time
@get:Rule val folder = TemporaryFolder() // a rule: setup and clean-up around every test
```

Test names: in `src/test` write the story in backticks (spaces are allowed). In `src/androidTest` a name may not contain spaces (the DEX format of Android refuses them below API 30), so write `givenX_whenY_thenZ`.

### Fake, stub, mock: test doubles

```kotlin
interface BookRepository { suspend fun load(): List<Book> }

class FakeBookRepository : BookRepository {              // a FAKE: small, in memory, really works
    var books = emptyList<Book>()
    var failWith: Exception? = null                      // the test sets it to make it fail
    override suspend fun load(): List<Book> { failWith?.let { throw it }; return books }
}
```

A class that needs a `BookRepository` (not the class that uses the internet) can get the fake in a test. Fake what is slow, unreliable or not yours (internet, clock, random). Use the real thing when it is cheap (a `DataStore` in a temporary file, a data class).

### Coroutines and Flow in tests

```kotlin
class BookViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()     // viewModelScope needs a Main thread

    @Test
    fun `given three books, when the screen starts, then it shows them`() = runTest {   // runTest: a test clock, no real waiting
        val viewModel = BookViewModel(FakeBookRepository())
        assertEquals(3, viewModel.state.value.books.size)        // a StateFlow always has a value
    }

    @Test
    fun `given a book, when buying it, then one event arrives`() = runTest {
        viewModel.events.test {                                  // Turbine: read a Flow one item at a time
            viewModel.onBuy("Dune")
            assertEquals(Event.Bought("Dune"), awaitItem())
            expectNoEvents()
        }
    }
}
// Wait for a value from a Flow:  viewModel.state.first { it.books.isNotEmpty() }
```

### A pretend internet (Ktor MockEngine)

```kotlin
val client = HttpClient(MockEngine { request ->
    respond(content = """{"title": "Dune"}""", status = HttpStatusCode.OK,
        headers = headersOf(HttpHeaders.ContentType, "application/json"))
}) { install(ContentNegotiation) { json() } }
```

### Room in a test (in `src/androidTest`)

```kotlin
val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BookDatabase::class.java).build()
// ... test ...
db.close()                                                       // @After, or an ExternalResource rule
@Test(expected = SQLiteConstraintException::class) fun ...       // a foreign key or primary key was violated
```

### Compose UI tests

```kotlin
@get:Rule val composeRule = createComposeRule()

@Test
fun givenTheButton_whenClicked_thenTheLambdaIsCalled() {   // androidTest: no spaces in the name
    var clicks = 0
    composeRule.setContent { MaterialTheme { BuyButton(onClick = { clicks++ }) } }   // show ONE composable
    composeRule.onNodeWithText("Buy").assertIsDisplayed()                            // find, then assert
    composeRule.onNodeWithText("Buy").performClick()                                 // find, then act
    assertEquals(1, clicks)
}
```

```kotlin
onNodeWithText("Buy")                          onNodeWithContentDescription("Add to cart")
onNodeWithText("Buy", useUnmergedTree = true)  // a button merges its icon and text: look inside
onAllNodesWithText("Book")                     // several nodes: .onFirst(), [2], .assertCountEquals(3)
assertIsDisplayed()  assertDoesNotExist()  assertIsEnabled()  assertTextEquals("Dune")
performClick()  performTextInput("abc")  performScrollTo()
composeRule.waitUntil(timeoutMillis = 5_000) { ... }     // wait for a condition, never Thread.sleep
composeRule.onRoot().printToLog("TREE")                  // print the semantics tree to Logcat: great for debugging
```

Texts: take them from the resources (`context.getString(R.string.retry)`) instead of writing "Retry" in the test. Then the test survives a typo fix and a phone in Greek.

### Run from the terminal

```bash
./gradlew testOceanDebugUnitTest            # all tests in src/test (the flavor and variant are part of the name)
./gradlew connectedOceanDebugAndroidTest    # all tests in src/androidTest, on the connected phone or emulator
```

Reports: `app/build/reports/tests/` and `app/build/reports/androidTests/`.

---

## Common errors and fixes

| Message | Likely cause | Fix |
|---|---|---|
| `Unresolved reference: X` | Missing import, typo, or missing dependency | Put the cursor on X, press **Alt+Enter** (Option+Enter on Mac), choose "Import" |
| `Type mismatch: inferred type is String? but String was expected` | A nullable value where a non-null one is needed | Use `?:` to give a default, or `?.`, or check for null |
| `@Composable invocations can only happen from the context of a @Composable function` | Calling a composable from a normal function or from `onClick` | Move it out of the lambda. Use state to decide what to show |
| `Modifier` not found or wrong `padding` | Wrong import | Use `androidx.compose.ui.Modifier` and `androidx.compose.foundation.layout.padding` |
| App crashes on start | Exception | Open **Logcat**, filter by "Error", find the line `Caused by:` |
| `java.net.UnknownHostException` | No internet, or the emulator has no network | Check the Wi-Fi of the laptop, restart the emulator |
| `Cleartext HTTP traffic not permitted` | You used `http://` instead of `https://` | Use `https://` |
| `SecurityException: Permission denied (missing INTERNET permission?)` | Manifest is missing the permission | Add `<uses-permission android:name="android.permission.INTERNET" />` |
| Screen does not update | State is not observed, or you changed a plain variable | Use `mutableStateOf`, or collect the `StateFlow` with `collectAsStateWithLifecycle()` |
| List jumps or loses state | Missing `key` in `LazyColumn` items | Add `key = { it.id }` |
| `Gradle sync failed` | Wrong version, no internet, or a typo in a `.kts` file | Read the message at the bottom. Try **File > Sync Project with Gradle Files** |
| `Duplicate class ...` | The same library added twice | Remove one of the dependencies |
| `Serializer for class X is not found` | Missing `@Serializable`, or the serialization plugin is not applied | Add `@Serializable` and check `alias(libs.plugins.kotlin.serialization)` |
| `Illegal input` / `MissingFieldException` | The JSON does not match your class | Check names with `@SerialName`, make missing fields nullable or give them defaults |
| `Unresolved reference: string` on `R.string.x` | You imported `android.R` | Import `com.etraveli.wanderlist.R` instead |
| Lint: `Querying resource values using LocalContext.current is not configuration-aware` | `LocalContext.current.getString(...)` in a composable | Use `LocalResources.current.getString(...)` |
| A text stays in English on a Greek phone | The name is missing in `values-el/strings.xml`, or is spelled differently | Use exactly the same `name` in both files |
| `Cannot create an instance of class ...ViewModel` | The ViewModel has constructor parameters but no factory | Pass `factory = ...` to `viewModel(...)` |
| `Unresolved reference: EditionLightColors` (or another name from a flavor folder) | Gradle is not synced, or the code is only in one flavor | **File > Sync Project with Gradle Files**. Check that every flavor has the file, with the same names |
| `Redeclaration` / `Duplicate class` for a class of a flavor | The same class is in `src/main` and in a flavor folder | Keep it only in the flavor folders |
| `Android resource linking failed ... string/x not found` for one flavor only | That flavor does not have the resource | Add it to `src/<flavor>/res/...`, or put a default in `src/main/res/...` |
| The app on the phone does not change after Run | You ran the other build variant | Check the variant in **Build Variants** |
| `Room cannot verify the data integrity. Looks like you've changed schema but forgot to update the version number` | You changed an entity but not `version` | Raise `version` in `@Database` by one |
| `A migration from X to Y was required but not found` | A higher version and no `Migration`, and no `fallbackToDestructiveMigration` | Add the `Migration`, or (only while developing) `fallbackToDestructiveMigration(dropAllTables = true)` |
| `There is a problem with the query: no such column: x` (a build error) | A typo in the SQL, or the column has another name (`@ColumnInfo`) | Check the column names in the entity |
| `X is not annotated with @Entity` / `Entity class must be annotated with @Entity` | A class in `@Database(entities = ...)` or in a `@Relation` is not a table | Add `@Entity`, and add the class to `entities` |
| `FOREIGN KEY constraint failed` | A row points to a row that does not exist (yet) | Insert the parent first (the region before the destination), in one `@Transaction` |
| `UNIQUE constraint failed` / `PRIMARY KEY` | `@Insert` of a row whose primary key already exists | Use `@Update`, `@Upsert` or `onConflict = OnConflictStrategy.IGNORE` |
| `Cannot access database on the main thread` | A DAO function that is not `suspend` and does not return a `Flow` | Make it `suspend` (or return a `Flow`) and call it from a coroutine |
| Warning: `column references a foreign key but it is not part of an index` | The foreign key column has no index | Add `indices = [Index("that_column")]` |
| `Method ... not mocked` / `RuntimeException: Stub!` in a test in `src/test` | The code calls an Android class (`Log`, `Context` ...) that does not exist on your computer | Keep that code out of the test, hide it behind an interface and use a fake, or move the test to `src/androidTest` |
| `Module with the Main dispatcher had failed to initialize` | A ViewModel test without a Main dispatcher | Add `@get:Rule val mainDispatcherRule = MainDispatcherRule()` |
| A test passes alone and fails in the whole run (or the other way round) | The tests share state (a file, a database, a variable in a `companion`) | A fresh start in every test: `@Before`, `TemporaryFolder`, an in-memory database |
| `Expected exactly '1' node but found '2' nodes` (Compose test) | The text is in more than one place (a search field and a card) | A more exact finder: `onNodeWithText(...)` for something that is only in one place, or `onAllNodesWithText(...)[0]` |
| `Expected exactly '1' node but could not find any node` for a button's text | The button merges its children into one node | `useUnmergedTree = true` |
| `No compose hierarchies found in the application` | The test did not call `setContent`, or the empty Activity is missing | Call `composeRule.setContent { ... }`; check `debugImplementation(libs.androidx.compose.ui.test.manifest)` |
| `NoSuchMethodException: android.hardware.input.InputManager.getInstance` | Old Espresso version on a very new Android | Use `androidx.test.espresso:espresso-core` 3.7.0 or newer |
| `Test run failed to complete. Instrumentation run failed` / `No connected devices` | No phone or emulator is running | Start an emulator, or connect a phone with USB debugging |
| `UncompletedCoroutinesError` / the test hangs | A coroutine never finishes (a `Flow` that never ends, collected without Turbine) | Use `.first()`, Turbine's `test { }`, or `backgroundScope.launch { }` |
| Test names with spaces do not run in `src/androidTest` | Old Android versions cannot have a space in a method name | Use `camelCase` or `snake_case` |
| Emulator is very slow | Not enough RAM | Close other apps, or use a physical phone |

---

## Android Studio shortcuts (Windows/Linux, Mac in brackets)

| Shortcut | What it does |
|---|---|
| `Shift` `Shift` | Search everything |
| `Ctrl+Shift+F` (`Cmd+Shift+F`) | Search in all files |
| `Alt+Enter` (`Option+Enter`) | Quick fix, import, suggestions |
| `Ctrl+Alt+L` (`Cmd+Option+L`) | Format the code |
| `Ctrl+B` (`Cmd+B`) | Go to definition |
| `Ctrl+/` (`Cmd+/`) | Comment or uncomment the line |
| `Ctrl+Space` | Code completion |
| `Ctrl+P` (`Cmd+P`) | Show the parameters of a function |
| `Ctrl+Shift+A` (`Cmd+Shift+A`) | Find any action by name |
| `Shift+F10` (`Ctrl+R`) | Run the app |
| `Ctrl+Alt+O` (`Ctrl+Option+O`) | Remove unused imports |

---

## Git (the few commands you need)

Full guide: [docs/git-workflow.md](docs/git-workflow.md). Message format: `Day 2: add search field`.

| I want to... | Command |
|---|---|
| See which branch I am on (should be `intern/<your-name>`) | `git branch --show-current` |
| See what I changed | `git status` |
| Include all changes in the next commit | `git add -A` |
| Save a commit | `git commit -m "Day 2: add search field"` |
| Upload my work | `git push` (first time on a branch: `git push -u origin intern/anna`) |
| Put changes aside, and bring them back | `git stash`, later `git stash pop` |
| Get the latest branches from the server | `git fetch origin` |
| Start the day's branch (day 2 to 6) | `git checkout -b intern/anna-day2 origin/day2/start` |
| Compare with a solution | `git diff origin/day2/solution --stat` |

Replace `anna` with your own first name.
