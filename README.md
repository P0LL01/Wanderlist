# Android Intern Course: Wanderlist

A 7-day, hands-on introduction to **Kotlin** and **Android with Jetpack Compose**.
Over seven sessions of about two hours each, you build **Wanderlist**, an app that lists the countries of the world as travel destinations. You can search, mark favourites, open a detail page with the weather in the capital, use the app offline, pick a dark theme, read it in Greek, build it as two editions with their own look, keep your own notes and trips in a database on the phone, and prove that it all works with automated tests.

You need no Android or Kotlin experience. You should know the basics of programming in any language.

## What you will build

| | |
|---|---|
| List screen | Search, a "Favourites only" filter, a flag, name, capital and region for every country |
| Detail screen | Big flag, details, current weather in the capital, favourite button |
| Loading, error and empty states | Spinner, "Retry" button, "No favourites yet" message |
| Works offline | The last downloaded list is saved on the device and shown when there is no internet |
| Polish | Light/dark switch that is remembered, Greek texts, animated hearts, a toast when a favourite is added or removed |
| A real product | "Updated 14:05" for the saved list, a "Surprise me" button with a dialog, pull to refresh, two editions (Ocean and Sunset) with their own colours, corners, font and texts |
| Your own data | The saved list in a Room database, a note for every destination, "Also in this region", trips with several destinations |
| Proof that it works | About 90 automated tests of four kinds: unit tests, tests with fakes, database tests and screen tests |

## Design

How the app should look is in **[`design/index.html`](design/index.html)**: colours, text styles, spacing, components and all screens (light and dark) with measurements. It is a web page: **clone the repository and open the file in a browser**. In Bitbucket or in a code editor it only shows the source code.

| System | How to open it |
|---|---|
| macOS | `open design/index.html` |
| Windows | `start design\index.html` |
| Linux | `xdg-open design/index.html` |
| Any | Double-click the file, or drag it into a browser window |
| Android Studio | Right-click `index.html` in the Project view, **Open in > Browser** |

The same values as tables are in [docs/design-spec.md](docs/design-spec.md). Use them from day 2, when you build the card and the screens.

## The seven days

| Day | Topic | You learn |
|---|---|---|
| 1 | Kotlin and first run | `val`/`var`, null safety, functions, collections and lambdas, data classes. Running an app on an emulator or phone. |
| 2 | Compose, state, navigation | Composables, `Modifier`, state, `LazyColumn`, `ViewModel`, navigation between screens |
| 3 | Real data | Coroutines, web requests with Ktor, JSON, loading and error states, images, saving data with DataStore, a saved list for offline use |
| 4 | Polish | A theme switch saved with DataStore, string resources and a Greek translation, animations, one-time events (Toast) |
| 5 | A real product | Dates and times with `java.time`, a floating action button, dialogs, pull to refresh, product flavors (two editions of one app) |
| 6 | A database (Room) | Tables (entities), DAOs, insert / query / update / delete, embedded objects, indexes, one-to-one, one-to-many and many-to-many relations, the Database Inspector |
| 7 | Testing | The test pyramid: local unit tests, fakes, testing coroutines and Flows, a fake internet, in-memory Room tests, Compose UI tests, an end-to-end test. Which test for what, and why |

Exercise sheets for each day are in [`exercises/`](exercises). Stuck? Open the **[cheat sheet](CHEATSHEET.md)**.

## Before day 1

Follow **[docs/pre-work.md](docs/pre-work.md)**. You can also do the downloads at the start of day 1 (the Kotlin part is planned to fill that time).

## Git: branches and pushing

Full guide with every command: **[docs/git-workflow.md](docs/git-workflow.md)**. The short version:

| Branch | What is in it | Who uses it |
|---|---|---|
| `day1/start` | The project with `TODO` comments. A clone opens this branch | **You start here on day 1** |
| `day1/solution` | Day 1 finished | Compare |
| `day2/start` | Day 1 finished, plus the `TODO` comments for day 2 | **You start here on day 2** |
| `day2/solution` | Day 2 finished | Compare |
| `day3/start` | Day 2 finished, plus the `TODO` comments for day 3 | **You start here on day 3** |
| `day3/solution` | Day 3 finished | Compare |
| `day4/start` | Day 3 finished, plus the `TODO` comments for day 4 | **You start here on day 4** |
| `day4/solution` | Day 4 finished | Compare |
| `day5/start` | Day 4 finished, plus the `TODO` comments for day 5 | **You start here on day 5** |
| `day5/solution` | Day 5 finished | Compare |
| `day6/start` | Day 5 finished, plus the `TODO` comments for day 6 | **You start here on day 6** |
| `day6/solution` | Day 6 finished | Compare |
| `day7/start` | Day 6 finished, plus the test files with `TODO` comments for day 7 | **You start here on day 7** |
| `day7/solution` | The finished app, with all tests | Compare |
| `intern/<your-name>` | **Your own work** | You commit and **push** here, and only here |
| `main` | Instructor material, no app | Not for you. If Android Studio finds nothing to run, you are probably on `main`: switch to your own branch |

The routine. Get the code on the branch `day1/start` and create your own branch from it (use your first name instead of `anna`). [docs/pre-work.md](docs/pre-work.md) walks you through this before day 1:

```bash
git clone -b day1/start ssh://git@git.etraveli.net:7999/mapp/android-intern-course.git
cd android-intern-course
git checkout -b intern/anna
```

During the day, save your work with a message in the format `Day N: what you did`, and push it. The first push needs `-u origin intern/anna`; after that a plain `git push` is enough:

```bash
git add -A
git commit -m "Day 1: show destinations in a list"
git push -u origin intern/anna
```

On day 2, 3, 4, 5, 6 and 7 everyone starts a **new branch from that day's start branch**, for example `git checkout -b intern/anna-day2 origin/day2/start`. So it does not matter how far you got the day before. The guide explains this step by step.

## Open the project

1. Start Android Studio and choose **Open**.
2. Pick the `android-intern-course` folder (the one with `settings.gradle.kts`).
3. Wait for "Gradle sync" to finish (the first time can take several minutes).
4. Press the green **Run** button.

If there is no Run configuration and no `app` module, Android Studio did not find the app: check that you are on your own branch or on `day1/start` (not `main`). Then **File > Close Project**, delete the hidden `.idea` folder in the project and open the folder again.

Tip: in Android Studio open **View > Tool Windows > TODO**. All the exercises of the day show up there (on `day1/start` to `day7/start`). The number of each `TODO` is the number of the exercise in `exercises/dayN.md`.

## Free web services used

No account and no API key is needed for any of them.

| Service | Used for |
|---|---|
| [World Bank countries API](https://api.worldbank.org/v2/country?format=json&per_page=300) | The list of countries, capitals and coordinates |
| [flagcdn.com](https://flagcdn.com) | Flag images |
| [Open-Meteo](https://open-meteo.com) | Current weather |

## Libraries

| Library | What it does |
|---|---|
| Jetpack Compose + Material 3 | Building the UI |
| Navigation Compose | Moving between screens |
| Lifecycle ViewModel | Keeping state alive (for example when you rotate the phone) |
| Ktor client + kotlinx.serialization | Web requests and JSON (serialization also describes the navigation routes) |
| Coil | Loading images from the internet |
| DataStore | Saving small amounts of data (favourites, the time of the last download, and the theme) |
| Room (with KSP) | A database on the phone: the saved list, notes and trips |
| JUnit, kotlinx-coroutines-test, Turbine | Tests on your computer: assertions, a test clock for coroutines, reading a `Flow` one value at a time |
| Ktor MockEngine | A pretend server for tests |
| Compose UI test, AndroidX Test | Tests on a phone or emulator: screens and the database |

## Project layout (final app)

```
app/src/main/java/com/etraveli/wanderlist/
  MainActivity.kt            entry point of the app
  WanderlistApplication.kt   creates long-lived objects once (AppContainer)
  model/                     plain Kotlin classes: Destination, Weather
  data/
    remote/                  talking to the internet (Ktor)
    local/                   saving data on the device: DataStore, and the Room database
                             (entities, DAOs, relations, WanderlistDatabase)
    DestinationRepository.kt an interface; AppDestinationRepository decides: internet or saved list?
    TravelRepository.kt      your notes and trips
  ui/
    WanderlistApp.kt         navigation
    theme/                   colours, shapes and typography
    components/              small reusable pieces (flag, heart, spinner)
    list/                    list screen, card, ViewModel, "Surprise me" dialog
    detail/                  detail screen, weather ViewModel, "My travel" (note, trips, region)
    trips/                   "My trips" screen
app/src/test/                tests that run on your computer (JVM): milliseconds
  java/.../testutil/         helpers: fake repository, fake DAO, pretend internet, test DataStore
app/src/androidTest/         tests that run on a phone or emulator: database and screens
app/src/ocean/, app/src/sunset/
  java/.../ui/theme/Edition.kt  the colours of one edition
  res/                          its name, tagline, corner size and font
```

## Rules of the course

- Ask questions at any moment. There are no stupid questions.
- Type the code yourself instead of copying. You remember what you type.
- Stuck? Read the error message first, then the cheat sheet, then ask a neighbour, then ask the instructor.
- Commit often and push at the end of each session. Messages look like `Day 2: add DestinationCard`.
