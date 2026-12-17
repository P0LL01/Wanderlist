# Day 7: Testing (how do you know it works?)

Goal: understand **the different kinds of tests in an Android app, when to use each one, and why**. You do not add a feature today. You write tests for the app you built, and you watch them catch bugs. On the way you meet unit tests, fakes, tests for coroutines and Flows, a pretend internet, a database that lives in memory, Compose UI tests and one end-to-end test.

**Start the day** on a new branch from `day7/start` (the commands are in [docs/git-workflow.md](../docs/git-workflow.md)):

```bash
git fetch origin
git checkout -b intern/anna-day7 origin/day7/start
git push -u origin intern/anna-day7
```

`day7/start` is the finished day 6 app, plus most of today's test files with their names and a `TODO` in each. **Not everything is there on purpose:** the interface, the test rule, the fakes and the first tests are things you **create yourself** in exercise 1 (and the database rule at the start of exercise 5). That is how you learn what each piece is for. **The number of a `TODO` is the number of the exercise below** (`TODO 3c` is step c of exercise 3). Open **View > Tool Windows > TODO** to see them all. The finished result is on `day7/solution`.

The exercises are split into **core** (everyone) and **stretch** (when you are fast). Stretch `TODO`s give fewer hints on purpose.
**Today the app barely changes.** Gradle already has the test libraries. The only change in the app is small: in exercise 1 you turn `AppDestinationRepository` into an *interface*.

**The unit-test folder does not compile when you start.** The test files already use the tools you are about to build (`MainDispatcherRule`, `FakeDestinationRepository`, ...), so Android Studio shows red errors in them. That is expected. It is gone when you finish exercise 1a to 1d.

In a test file, every test you must write looks like this. Replace the `TODO(...)` line with your test, and keep the name or choose a better one. The three comments are the shape of every test (see "How we write a test" below):

```kotlin
@Test
fun `given an aggregate, when converting it, then it is dropped`() {
    // TODO 2a: The region "Aggregates" (the World, the Euro area ...) is not a country: ...
    //
    // Given
    // When
    // Then
    TODO("Write this test")      // <- delete this line when you write the test
}
```

The tests that are **not** `TODO`s are finished: they are your examples, read them first. A `TODO(...)` test **fails (red)** on purpose. Your job is to make everything **green**. If you are stuck on a test, look at the solution: `git diff origin/day7/solution -- <file>`.

## Warm-up quiz (5 minutes)

1. How do you know today that the search on the list screen works? How do you know it still works after you changed something on day 5?
2. You found a bug in the "Favourites only" filter and you fixed it. What could you do so that nobody can break it again without noticing?
3. Which is faster to check: "Greece appears when I type `gre`" or "the note I save is still there after a restart"? Why?

## Testing in 5 minutes

A **test** is code that runs your code and checks the result. You run it again and again, in seconds, instead of tapping through the app by hand. Tests give you three things: you find bugs **before** your users do, you can change code **without fear** (a red test tells you what you broke), and the tests show **how the code is meant to be used**.

Tests are not all the same. Some are fast and small, some are slow and realistic. A good app has **many small tests and a few big ones**. This shape is called the **test pyramid**:

```
            /\
           /  \         End-to-end: the real app, a real phone       few, slow (10 s), can be flaky
          /----\
         /      \       UI tests: one screen, state in, clicks out   some, 1 s each, needs a phone
        /--------\
       /          \     Database tests: real SQL, in memory          some, 100 ms, needs a phone
      /------------\
     /              \   Unit tests: one function or one class        MANY, 1 ms each, on your computer
    /________________\
```

| Kind | Folder | Where it runs | What it checks | Example from Wanderlist |
|---|---|---|---|---|
| **Local unit test** | `src/test` | Your computer (the JVM). No phone | Logic: functions, mapping, a ViewModel with fakes | `ListUiStateTest`: does the search ignore capital letters? |
| **Integration test** (on the computer) | `src/test` | Your computer | Several real classes together, with a fake at the edges | `AppDestinationRepositoryTest`: internet first, the saved list when it fails |
| **Instrumented test** (database) | `src/androidTest` | Phone or emulator | Things that only work on Android: SQLite, Room | `WanderlistDatabaseTest`: does deleting a trip delete its rows in `trip_destinations`? |
| **UI test** (Compose) | `src/androidTest` | Phone or emulator | One screen or one composable: what it shows, what a tap does | `DestinationListScreenTest`: the error state shows "Retry" |
| **End-to-end test** | `src/androidTest` | Phone or emulator | The whole app on a real path | `AppFlowTest`: search for Greece, open it, go back |

**Which test for what?** Test at the **lowest** level that can catch the bug. A bug in "which destinations are visible?" is plain Kotlin: a unit test finds it in 1 millisecond. Do not start the whole app for that. Go up only when the lower level cannot see the problem: SQL needs a real database, a button needs a screen, a missing click handler needs the real navigation.

## How we write a test

Every test tells a small story in three parts: **Given** (the starting situation), **When** (the one thing we do), **Then** (what must be true afterwards). You may know it as Arrange, Act, Assert: it is the same idea with other words. The **name** of the test tells the same story in one sentence:

```kotlin
@Test
fun `given a destination, when asking for the flag url, then it uses the lowercase iso code`() {
    // Given
    val greece = Destination("GR", "Greece", "Athens", "Europe & Central Asia", 37.98, 23.73)

    // When
    val url = greece.flagUrl

    // Then
    assertEquals("https://flagcdn.com/w320/gr.png", url)
}
```

- Write the three comments first, then fill them. If you cannot say what the **When** is, you do not know yet what you are testing.
- Usually **one When** per test. If you need two, ask yourself if they are two tests. (A few tests today walk a short story, "toggle, wait, toggle again", with a When and a Then twice. That is fine when the second step depends on the first.)
- Small tests can merge the parts: `// Given + When` or `// When + Then`. Do not leave a part out because you are lazy: leave it out because there is nothing in it.
- **Names with spaces (backticks)** work in `src/test`. In `src/androidTest` they do **not**: Android's DEX format does not allow spaces in a method name below API 30, and the app supports API 26. Try it: Gradle stops with `Space characters in SimpleName ... are not allowed prior to DEX version 040`. So tests that run on a phone use `givenX_whenY_thenZ`, in the same order, with underscores between the parts.

| Word | What it is |
|---|---|
| **Assert** | A check: `assertEquals(expected, actual)`. If it is false, the test **fails** (red). No failed assert = **passes** (green) |
| **Given, When, Then** | The three parts of almost every test: the starting situation, the one action, the check. Also called Arrange, Act, Assert |
| **JUnit** | The library that finds the functions with `@Test`, runs them and reports red or green |
| **Rule** | Code that runs around every test (set something up, clean up). `@get:Rule` |
| **Test double** | A stand-in for a real part. A **stub** gives fixed answers. A **fake** is a small, working version that lives in memory (a `Map` instead of a database). A **mock** also remembers how it was called, so the test can check that |
| **Hermetic** | A test that needs nothing from outside: no internet, no clock, no files from an earlier run. It gives the same result on every computer, every time |
| **Flaky** | A test that sometimes passes and sometimes fails with the same code. Worse than no test: people stop believing red |
| **Regression** | Something that worked and broke. A test written for a bug stops it from coming back |
| **Coverage** | The part of your code that the tests ran. It tells you what is **not** tested, not that the rest is good |

When do you **fake** something and when do you use the **real** thing?

- **Fake** what is slow, unreliable, or not under your control: the internet, the clock, random numbers, the real phone. (`FakeDestinationRepository`, MockEngine.)
- **Use the real thing** when it is fast and behaves the same: a data class, a `DataStore` in a temporary file, an in-memory database. A test with real parts shows more than a test where everything is a fake.

What **not** to test: the libraries (Room works, Compose works), and code with no decisions (a getter). Test **your** decisions: filters, conversions, "what if there is no internet", "what if the text is empty".

## What is new in the project

| File | What it is | Exercises |
|---|---|---|
| `gradle/libs.versions.toml`, `app/build.gradle.kts` | The test libraries and the test runner. **Finished** | - |
| `data/DestinationRepository.kt` | The class that decides internet or saved list. **You** turn it into an interface and a class `AppDestinationRepository` | 1a |
| `app/src/test/.../testutil/` | `MainDispatcherRule`, `FakeDestinationRepository`, `FakeDestinationDao`: **you create them**. `mockHttpClient` and `testDataStore` are **finished**: they are glue code for libraries, not ideas to learn | 1b to 1d |
| `app/src/test/.../model/` | `DestinationTest`, `WeatherDescriptionTest`: **you create them**, your first tests | 1e |
| `app/src/test/.../data/remote/CountryDtoTest.kt` | The World Bank list: which entries are dropped | 2a |
| `app/src/test/.../ui/list/FormatLastUpdatedTest.kt`, `ListUiStateTest.kt` | Dates and the search filter | 2b, 2c |
| `app/src/test/.../ui/list/DestinationsViewModelTest.kt` | The ViewModel of the list, with a fake repository | 3 |
| `app/src/test/.../data/remote/WanderlistApiTest.kt`, `data/AppDestinationRepositoryTest.kt` | The API and the repository, with a pretend internet | 4 |
| `app/src/test/.../data/local/EntityMappingTest.kt` | Tables to models and back. **Finished**: example | - |
| `app/src/androidTest/.../data/local/` | `InMemoryDatabaseRule`: **you create it**. `WanderlistDatabaseTest` | 5 |
| `app/src/androidTest/.../ui/` | `StatusMessagesTest`, `SurpriseDialogTest` (**finished**), `FavouriteButtonTest`, `DestinationCardTest`, `DestinationListScreenTest` | 6 |
| `app/src/androidTest/.../data/TravelRepositoryTest.kt` | The repository on a real database | 7 |
| `app/src/androidTest/.../AppFlowTest.kt` | The real app, from the first screen | 8 |

## How to run tests

- **One test:** click the green arrow next to `@Test` and choose **Run '...'**. A list of green and red tests opens at the bottom. Click a red one to read why.
- **A whole file or folder:** right-click it in the Project view, **Run 'Tests in ...'**.
- **Where it runs:** a test in `src/test` runs on your computer at once. A test in `src/androidTest` installs the app and a test app on the emulator or phone and runs there (about 30 seconds the first time). Start an emulator first.
- **Build variant:** the app has two editions. Tests run for the one selected in **Build Variants** (`oceanDebug`). The test code is the same for both.
- **From the terminal:** `./gradlew testOceanDebugUnitTest` and `./gradlew connectedOceanDebugAndroidTest`. The reports are in `app/build/reports/`.

A test is a **detective story with a rule**: first make it **fail for the right reason** (red), then make it pass (green). A test that you never saw red could be a test that checks nothing.

## Core

### 1. Build your toolbox (40 minutes)

Before you can test the app you need three tools. A test must not use the real internet, the real database or the real *Main* thread of a phone, so you make stand-ins for them. You build them **now**, one by one, and you learn why each one exists. The test files that wait for you already use them by name, so **keep the names exactly**.

**1a. Make `AppDestinationRepository` an interface** (`data/DestinationRepository.kt`, the app code).
Today `AppDestinationRepository` is a class that talks to the internet. `DestinationsViewModel` asks for exactly that class, so a test cannot give it anything else. If the ViewModel only asks for a **list of promises** (an interface), a test can hand it any object that keeps them.

1. Rename the class `AppDestinationRepository` to `AppDestinationRepository`: click the name, **Shift+F6** (Refactor > Rename). Android Studio fixes the places that use it.
2. In the same file, write an `interface DestinationRepository` with the three things the screens use: `lastUpdated` (a `Flow<Long?>`), `getDestinations()` and `getWeather(destination)`. Give it a short comment. (Shortcut: **Refactor > Extract Interface** on `AppDestinationRepository` does the typing for you.)
3. Make `AppDestinationRepository` implement it: `class AppDestinationRepository(...) : DestinationRepository`, and add `override` to the three members.
4. In `WanderlistApplication.kt`, the property `repository` must have the **interface** as its type and the **real class** as its value: `val repository: DestinationRepository = AppDestinationRepository(...)`.

Check: run the app, nothing should look different. The compiler tells you if a screen still asks for the concrete class.

```kotlin
interface DestinationRepository {
    val lastUpdated: Flow<Long?>
    suspend fun getDestinations(): List<Destination>
    suspend fun getWeather(destination: Destination): Weather
}

class AppDestinationRepository(private val api: WanderlistApi, private val cache: DestinationsCache) : DestinationRepository {
    override val lastUpdated: Flow<Long?> = cache.savedAt
    override suspend fun getDestinations(): List<Destination> = ...   // the old code, unchanged
    override suspend fun getWeather(destination: Destination): Weather = ...
}
```

**1b. `MainDispatcherRule`** (new file in `app/src/test/java/com/etraveli/wanderlist/testutil/`).
A ViewModel launches its coroutines on `Dispatchers.Main`, the thread that draws the screen. On your computer there is no such thread, so every ViewModel test would crash. A JUnit **rule** runs code around each test: this one puts a test dispatcher in place of Main before the test and removes it after. The test files use it as `@get:Rule val mainDispatcherRule = MainDispatcherRule()`.

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) { /* TODO: make `dispatcher` the Main dispatcher */ }
    override fun finished(description: Description) { /* TODO: put the real Main back */ }
}
```

Hints: `Dispatchers.setMain(...)` and `Dispatchers.resetMain()` are in `kotlinx.coroutines.test`. *Unconfined* means a coroutine starts at once, in the order of the code, which keeps simple tests simple. Why must `finished` put Main back? (Think about the next test.)

**1c. `FakeDestinationRepository`** (same folder). A **fake** is a small, working copy of the real thing that lives in memory. It must implement the interface from 1a, and the tests control it from the outside. This is exactly what the tests use, so build it with these names:

| Member | What it does |
|---|---|
| constructor `destinations: List<Destination> = emptyList()` (a `var`) | what the "server" answers |
| `var failWith: Exception? = null` | when set, `getDestinations()` and `getWeather()` throw it, like a lost connection |
| `var gate: CompletableDeferred<Unit>? = null` | when set, `getDestinations()` waits until the test completes it. That is how a test can **see** the Loading state |
| `var callCount` (only the class itself may change it) | how many times `getDestinations()` was called |
| `var weather` | what `getWeather()` returns. Start with `Weather(temperatureCelsius = 21.4, descriptionRes = R.string.weather_clear_sky)` |
| `override val lastUpdated` | a `MutableStateFlow<Long?>(null)` |

Order inside `getDestinations()`: count the call, wait for the gate, throw `failWith`, return `destinations`.

```kotlin
class FakeDestinationRepository(var destinations: List<Destination> = emptyList()) : DestinationRepository {
    var failWith: Exception? = null
    // TODO: gate, callCount, weather, lastUpdated

    override suspend fun getDestinations(): List<Destination> {
        // TODO: count, wait for the gate, throw failWith, return destinations
    }
    // TODO: getWeather
}
```

**1d. `FakeDestinationDao`** (same folder). `DestinationDao` is an interface (see `Daos.kt`), so a plain `Map` can replace the Room database in tests on your computer. Write `class FakeDestinationDao : DestinationDao` (on the red class name press **Alt+Enter**, **Implement members**). Keep the rows in a `linkedMapOf<String, DestinationEntity>()` with the `iso2` as key:

- `getAll()` returns the rows sorted by `name`.
- `upsertDestinations(list)` puts every entity in the map by its `iso2` (an existing key is replaced: that is an upsert).
- `upsertRegions(...)` does nothing: the fake has no regions.
- `observeWithNote(...)` and `observeRegion(...)` are not needed in `src/test`: return `flowOf(null)`.

The real SQL (foreign keys, cascade) is **not** tested by this fake. That is the job of exercise 5. What does the fake give you? (A repository test that takes milliseconds and needs no phone.)

**1e. Your first tests, from scratch.** Now the unit tests compile. Create `app/src/test/java/com/etraveli/wanderlist/model/DestinationTest.kt` and `WeatherDescriptionTest.kt`. Use the Given, When, Then shape and a backtick name for every test. Look at the example in "How we write a test" first. The cases:

| Test class | Given | When | Then |
|---|---|---|---|
| `DestinationTest` | `Destination("GR", "Greece", "Athens", "Europe & Central Asia", 37.98, 23.73)` | `flagUrl` | `"https://flagcdn.com/w320/gr.png"` (lowercase code) |
| `DestinationTest` | the same Greece | `describe()` | `"Greece - capital Athens (Europe & Central Asia)"` |
| `WeatherDescriptionTest` | code `0` | `weatherDescription(0)` | `R.string.weather_clear_sky` |
| `WeatherDescriptionTest` | every code from `61` to `67` | `weatherDescription(code)` | `R.string.weather_rain` (use a loop, and give `assertEquals` a message with the code so a failure says which one) |
| `WeatherDescriptionTest` | code `1234` | `weatherDescription(1234)` | `R.string.weather_unknown` |

Open `model/Destination.kt` and `model/Weather.kt` (the function `weatherDescription`) to see the code under test. Run both classes: green? Then change an expected text on purpose, read the red message, and change it back. **Now run all unit tests:** 49 tests, and the ones with a `TODO` are red. That is the rest of today.

### 2. More unit tests (25 minutes)

Unit tests are the base of the pyramid: plain Kotlin, no phone, about a millisecond each. They are best for code that takes an input and returns a result. You wrote the first ones in exercise 1e.

1. Read the finished test `given a normal country, when converting it, then it becomes a destination` in `CountryDtoTest.kt`. Do you see Given, When, Then?
2. `TODO 2a` in `CountryDtoTest.kt`: the World Bank list contains groups ("World", "Euro area") and places without a capital. Write the four missing tests. The helper `dto(...)` builds an input where you only write what the test is about.
3. `TODO 2b` in `FormatLastUpdatedTest.kt`: dates. Look at the function `formatLastUpdated` in `LastUpdated.kt`: the language and the time zone are **parameters**. Write the three missing tests.
4. `TODO 2c` in `ListUiStateTest.kt`: the search and "Favourites only" filter. Work out what the result **should** be before you run the test.
5. **Break the code on purpose.** Run all tests (green). Then, in the app code, change `contains` to `startsWith` in `ListUiState.visibleDestinations` (`DestinationsViewModel.kt`). Run again: which tests turn red, and what does the message say? Undo it. Try a second one: remove `.trim()` from the region in `CountryDto.toDestinationOrNull()` (`Dtos.kt`).

Questions: why does `formatLastUpdated` get the time zone as a parameter, and not read `ZoneId.systemDefault()` inside? (A test that passes in Athens and fails on a computer in Tokyo.) The tests check `"14:05" in text`, not the whole text. Why? (The exact text can differ between Java and Android.)

### 3. Fakes and the ViewModel (35 minutes)

`DestinationsViewModel` needs a repository and a favourites store. In a test we do not want the internet or the database: they are slow and can fail for reasons that have nothing to do with our code. So the test gives the ViewModel **doubles**:

- `FakeDestinationRepository` (**yours**, 1c): a repository in memory. The test sets `destinations`, or `failWith` to make it fail, or `gate` to make it wait. It works because the ViewModel only knows the **interface** `AppDestinationRepository` (**yours**, 1a).
- a real `FavouritesStore` on a DataStore in a temporary file: fast, so no fake needed.
- `MainDispatcherRule` (**yours**, 1b): the ViewModel launches coroutines on the *Main* thread. There is none on your computer, so the rule swaps it for a test dispatcher.

Open `DestinationsViewModelTest.kt`. Read the first two tests (finished) and the helper `viewModel()`. Then:

1. `TODO 3a`: when loading fails, the state is `Error`; after a retry (the internet is back) it is `Content` again.
2. `TODO 3b`: pull to refresh. When it fails, the screen keeps the list (it must **not** show the error screen). When it works, the new list is shown.
3. `TODO 3c`: the search filters, and a favourite is saved and removed. The favourite goes through the DataStore and comes back as a `Flow`, so it arrives a moment later: wait for it with `state.first { ... }`.
4. `TODO 3d`: **Turbine**. `flow.test { awaitItem() }` reads a Flow one value at a time. Use it to check the order **Loading, then Content**, and the one-time events (the toast): Added, then Removed.
5. `TODO 3e`: "Surprise me". It picks at random. How do you test something random? (Many tries, and check the **rule**, not one result.)
6. Run the whole class. How long does it take?

Questions: a test with `repeat(20)` can still pass by luck. How could the ViewModel be changed so that the test needs no luck? (Think: pass the `Random` in.) What does `runTest` do with a `delay(10_000)`: does the test wait 10 seconds?

### 4. A pretend internet (20 minutes)

`WanderlistApi` and the repository are the places where the app meets the internet. A test must never call the real World Bank: it needs the network, it is slow, and the answer changes. Ktor has `MockEngine`: the client is the real one, but instead of going to the internet every request is answered by a lambda in the test.

1. Open `WanderlistApiTest.kt`. Read the finished test and the helpers `mockHttpClient` and `respondJson` in `testutil/TestHttpClient.kt`.
2. `TODO 4a`: three more tests: the request goes to the right address, the weather code becomes the right text, and an HTTP error becomes an exception.
3. `TODO 4b` in `AppDestinationRepositoryTest.kt`: this one is an **integration test**: the real repository, the real API code and the real cache, with a pretend internet and a map instead of the database (your `FakeDestinationDao` from 1d). Test the rule of day 3: internet first, the saved list when the internet fails, and an error when there is neither.

Questions: your pretend server answers whatever **you** typed. What if the World Bank changes its JSON tomorrow? Which test would still be green? What does that tell you about the limits of tests with a mock server?

### 5. A database in memory (35 minutes)

Room generates SQL, and SQL can be wrong in ways the compiler does not see. To test it we need a **real database**. SQLite is part of Android, so these tests are **instrumented**: they run on the emulator or phone. A rule creates the database in memory before every test and throws it away after, so every test starts with an empty database and the tests cannot disturb each other. You write that rule now, the same idea as `MainDispatcherRule` in 1b.

**Start an emulator first.**

1. **`InMemoryDatabaseRule`**: create `app/src/androidTest/java/com/etraveli/wanderlist/data/local/InMemoryDatabaseRule.kt` (package `com.etraveli.wanderlist.data.local`). The tests use `databaseRule.database`. This time the rule extends `ExternalResource`, which has two functions to override: `before()` and `after()`.

```kotlin
class InMemoryDatabaseRule : ExternalResource() {
    lateinit var database: WanderlistDatabase
        private set                                   // the tests may read it, not replace it

    override fun before() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = TODO("Room.inMemoryDatabaseBuilder(context, WanderlistDatabase::class.java).build()")
    }

    override fun after() { /* TODO: close the database */ }
}
```

   Why *in memory*? (No file is left behind, and it is fast.) Why does this rule need a `Context`, and where does it get one? (`ApplicationProvider`: the test runs on a phone, so there is a real one.)

Open `WanderlistDatabaseTest.kt`; it is in `src/androidTest`. Read the `@Before` function: three destinations are saved before every test, so the **Given** of every test already has data.

2. `TODO 5a`: destinations. The two coordinates come back from the embedded columns. **Upsert** updates a row and keeps its note. A destination with a region that does not exist is refused.
3. `TODO 5b`: notes (one-to-one). A second note for the same destination and a note for an unknown destination are refused. `observeWithNote` emits again when the note changes: use Turbine.
4. `TODO 5c`: the region (one-to-many).
5. `TODO 5d`: trips (many-to-many). Adding twice is ignored. Deleting a trip removes its rows in `trip_destinations` but not the destinations.
6. **Break it on purpose.** In `Daos.kt`, change `@Upsert` of `upsertDestinations` to `@Insert(onConflict = OnConflictStrategy.REPLACE)`. Run the tests: which one catches it? (Remember exercise 2 of day 6: the note was gone after a refresh.) Undo it.

Questions: why can these tests not run on your computer like the unit tests? Why must every test start with an empty database? What would happen to the Database Inspector: does it show anything of these tests?

### 6. Testing a screen (25 minutes)

A Compose UI test shows **one composable** in a tiny Activity, finds elements the way a user sees them (by text or by description), and acts: tap, type. It works well because our screens are **stateless**: they get a state and report events. The test can give any state (loading, error, empty) without a ViewModel, the internet or navigation.

Open `StatusMessagesTest.kt` (finished) and read it: `setContent`, `onNodeWithText`, `assertIsDisplayed`, `performClick`. Texts come from `string(R.string...)` in the test, not typed: the test then survives a fixed typo and a phone set to Greek.

1. `TODO 6a` in `FavouriteButtonTest.kt`: the heart shows the right description for a favourite, and a tap is reported upwards.
2. `TODO 6b` in `DestinationCardTest.kt`: a tap on the card and a tap on the heart are two different events. Check that one does not trigger the other.
3. `TODO 6c` in `DestinationListScreenTest.kt`: one test per state: loading, error with a working Retry, "Favourites only" without favourites, and the Surprise button. The helper `show(state)` is ready.
4. `TODO 6d`: **state hoisting in a test.** The test keeps the state itself and updates it when the screen reports a new search text, exactly like the ViewModel. Type into the search field and check that the list is filtered.
5. Stuck because a node is not found? Add `composeRule.onRoot().printToLog("TREE")` and read the tree in **Logcat**.

Questions: why do we look for `onNodeWithContentDescription` and not for a pixel position? What does `useUnmergedTree = true` do, and why does the Surprise button need it? Could we have written this test if `DestinationListScreen` created its own ViewModel inside?

## Stretch

### 7. The repository on a real database

`TODO 7` in `TravelRepositoryTest.kt` (`src/androidTest`): `TravelRepository.saveNote` decides between insert, update and delete. Write the six tests. Is this a unit test or an integration test? Which of them would you also write as a unit test with a fake DAO, and what would you lose?

### 8. One end-to-end test

`TODO 8` in `AppFlowTest.kt`: the real app: wait for the list, search for Greece, open it, go back. Run it. Then turn on airplane mode in the emulator and run it again. What happens, and why? Which tests of today would not care?
Rule of thumb: **few** end-to-end tests, for the most important path. Each one is slow, needs the internet, and uses the data of the app on the phone.

### 9. Find the gap

Right-click the folder `app/src/test` and choose **Run 'Tests in ...' with Coverage**. Open the coverage report: which files have no tests at all? Pick one (for example `TripsViewModel`) and write a test for it **without** any `TODO` to help you. Which kind of test will it be, and which fakes do you need?

## Wrap-up

- Run **all** unit tests and **all** instrumented tests. Everything green? Show the count to your neighbour.
- Look at the names of your tests: can a teammate read the list and know what the app does, without opening a single test?
- Commit and push: `git add -A && git commit -m "Day 7: unit, database and UI tests" && git push`.

## Discussion questions

1. A teammate says "we have 90% coverage, so the app works". What is wrong with that sentence?
2. Which of today's tests would you run on every commit, and which only before a release? Why?
3. You made `AppDestinationRepository` an interface only so that a test can use a fake. Is that a good reason to change production code? What else does the interface give us?
4. A UI test fails once in twenty runs, and nobody knows why. What do you do with it?
5. A mock server and a fake repository both answer what the test wants. What kind of bug can each of them never find? What can find it?
6. Where would you put a test that checks the Greek translation: unit, UI or end-to-end?
7. In exercise 1 you built four helpers yourself. Which one would you have found hardest to invent without help, and why does a test need it?

## Where to go next

| Topic | Why |
|---|---|
| Test-driven development (TDD) | Write the failing test first, then the code. The red step proves that the test can fail |
| Testing migrations | `MigrationTestHelper` opens an old database file and checks that your `Migration` keeps the notes |
| Robolectric | Runs Android code (and even Room) on your computer, faster than an emulator, less realistic |
| Mocking libraries (MockK) | Mocks that also record calls: `verify { repository.save(note) }`. Use them with care: tests that copy the code break at every refactor |
| Screenshot tests | Compare a picture of a screen with an approved one: finds colours, spacing and Greek texts that are too long |
| Test tags (`Modifier.testTag`) | A stable name for a node that has no text, such as a card or an icon |
| Continuous integration (CI) | A server that runs all tests on every push, so a red test blocks a merge |
| Accessibility checks | `enableAccessibilityChecks()` finds buttons without a description and touch targets that are too small |
