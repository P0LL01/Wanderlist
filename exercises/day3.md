# Day 3: Real data

Goal: replace the hard-coded list with real data from the internet, save favourites on the device, and handle loading, errors and offline use.

**Start the day** on a new branch from `day3/start` (the commands are in [docs/git-workflow.md](../docs/git-workflow.md)):

```bash
git fetch origin
git checkout -b intern/anna-day3 origin/day3/start
git push -u origin intern/anna-day3
```

`day3/start` is the finished day 2 app with all of today's files already created. **The number of a `TODO` is the number of the exercise below** (`TODO 3c` is step c of exercise 3). Open **View > Tool Windows > TODO** to see them all. The finished result is on `day3/solution`.

This is the biggest day. The exercises are split into **core** (everyone) and **stretch** (when you are fast). Stretch `TODO`s give fewer hints on purpose.
The app compiles and runs at every step. If you fall behind, take the step from the solution and go on: `git diff origin/day3/solution -- <file>`.

## Warm-up quiz (5 minutes)

1. What problem does a `ViewModel` solve?
2. What is "state hoisting"?
3. What is the difference between `remember` and `rememberSaveable`?

## What is new in the project

The libraries for today are already added: Ktor (HTTP client), kotlinx.serialization (JSON), Coil (images) and DataStore (saving on the device). Look at `gradle/libs.versions.toml` once.

| File | What it is | Exercises |
|---|---|---|
| `AndroidManifest.xml` | Permissions of the app | 3 |
| `data/remote/Dtos.kt` | Classes that mirror the JSON | 3 |
| `data/remote/WanderlistApi.kt` | The HTTP calls | 3, 8 |
| `ui/list/DestinationsViewModel.kt` | Loads the list, keeps the state | 3, 4, 6 |
| `ui/list/DestinationListScreen.kt` | Loading, error and empty screens | 4, 6, 9 |
| `ui/components/StatusMessages.kt` | Spinner, error with Retry, empty text. **Finished** | 4 |
| `model/Destination.kt` | The flag address | 5 |
| `ui/components/FlagImage.kt` | The flag from the internet | 5 |
| `data/local/Stores.kt` | Favourites and the saved list on the device | 6, 7 |
| `data/DestinationRepository.kt` | Decides: network or saved list | 7 |
| `ui/detail/WeatherViewModel.kt`, `DestinationDetailScreen.kt`, `ui/WanderlistApp.kt` | The weather | 8 |
| `WanderlistApplication.kt` | Creates the API, stores and repository once. **Finished**: read it | - |

## Core

### 1. Look at the data first (10 minutes)

Open these in the browser:

- <https://api.worldbank.org/v2/country?format=json&per_page=300>
- <https://api.open-meteo.com/v1/forecast?latitude=59.33&longitude=18.07&current=temperature_2m,weather_code>

Answer:
1. What is different about the shape of the World Bank answer (look at the very first character)?
2. What entries in the list are not real countries?
3. Which fields are written as text but are really numbers?

### 2. Coroutines in 10 minutes

Read the "Coroutines" part of the cheat sheet. Then discuss:
- Why must a network call not run on the main thread?
- What does `suspend` mean? What does `viewModelScope.launch { }` do?

### 3. Ktor and JSON (30 minutes)

1. `TODO 3a` in `AndroidManifest.xml`: the `INTERNET` permission. Do it **last** in this exercise: first see what happens without it.
2. `TODO 3b` in `Dtos.kt`: the missing fields of `CountryDto`. Compare with one country in the browser.
3. `TODO 3c`: `toDestinationOrNull()`. It returns `null` for entries in the region `"Aggregates"` and for entries without a capital or coordinates.
4. `TODO 3d` in `WanderlistApi.kt`: turn the DTOs into `Destination`s with **`mapNotNull`**. Read the rest of the function: the request is already written.
5. `TODO 3e` in `DestinationsViewModel.kt`: call the repository in a coroutine and log the result with `Log.d`. Run the app. It crashes: find the first red line in **Logcat**. What does it say?
6. Now do `TODO 3a` and run again. Logcat should show about 200 destinations. (The screen still shows the sample list; that changes in exercise 4.)

### 4. Loading and error states (20 minutes)

`LoadState` is ready at the top of `DestinationsViewModel.kt`: a `sealed interface` with `Loading`, `Error(message)` and `Content`.

1. `TODO 4a`: in `load()`, set `Loading`, then `Content` with the list, or `Error` in the `catch`. Remember to rethrow `CancellationException`.
2. `TODO 4b`: start with an empty `ListUiState()`. No more sample data.
3. `TODO 4c` in `DestinationListScreen.kt`: `when (state.loadState)`: a spinner, an error with a **Retry** button, or the list.
4. Test the error state: turn on **airplane mode** and start the app. Turn it off and tap **Retry**.

### 5. Flags with Coil (10 minutes)

1. `TODO 5a` in `Destination.kt`: `flagUrl` returns `https://flagcdn.com/w320/se.png` for Sweden.
2. `TODO 5b`: `FlagImage` with `AsyncImage`, clipped to a circle.
3. `TODO 5c`: use `FlagImage` instead of `FlagPlaceholder` in the card and on the detail screen.

### 6. Favourites that stay (20 minutes)

1. `TODO 6a` and `6b` in `Stores.kt`: `FavouritesStore` reads the favourites as a `Flow` and saves a change with `toggle`.
2. `TODO 6c` in the ViewModel: collect the flow into the state.
3. `TODO 6d`: `onToggleFavourite` calls `favouritesStore.toggle(iso2)`.
4. Test: mark favourites, **kill the app**, start it again. They must still be there.
5. `TODO 6e`: show "No favourites yet" when "Favourites only" is on and there are no favourites.

## Stretch

### 7. Keep the list when you are offline

1. `TODO 7a` and `7b` in `Stores.kt`: `DestinationsCache` saves the list as JSON text and reads it back.
2. `TODO 7c` in `AppDestinationRepository.kt`: try the internet and save the list; when the internet fails, return the saved list; when nothing is saved, throw the error so the screen shows "Retry".

The ViewModel does not change: it already calls the repository.

Test: start the app online once. Then turn on airplane mode and restart the app: the list is still there. Then use **App info > Storage > Clear storage** and start it again in airplane mode: now you see the error.

Discuss: Why is this better than saving each country in a database? When would you need Room?

### 8. Weather on the detail screen

1. `TODO 8a` in `WanderlistApi.kt`: call Open-Meteo with the capital's coordinates.
2. `TODO 8b` in `WeatherViewModel.kt`: load the weather into `WeatherUiState`.
3. `TODO 8c` and `8d`: show the weather card on the detail screen (the card `WeatherBlock` is ready).
4. Look at `weatherDescription(code)` in `Weather.kt` and add two more cases.

### 9. Refresh (extra)

`TODO 9` in `DestinationListScreen.kt`: a refresh button in the top bar that loads the list again.

## Wrap-up

- Run the app on a phone, show it to your neighbour.
- Commit and push: `git add -A && git commit -m "Day 3: real data, favourites and offline list" && git push`.

## Where to go next

| Topic | Why |
|---|---|
| Room | A database for lists, relations and search |
| Dependency injection (Hilt/Koin) | What our `AppContainer` does, automated |
| Unit and UI tests | `ViewModel` tests, Compose UI tests |
| Material 3 theming and dynamic colour | Make it look great |
| Kotlin Flow in depth | `combine`, `stateIn`, `flatMapLatest` |
| Architecture guide | <https://developer.android.com/topic/architecture> |
| Our real app | Read how the same ideas look in a big codebase |
