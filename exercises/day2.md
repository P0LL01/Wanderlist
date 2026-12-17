# Day 2: Compose, state and navigation

Goal: turn the text list into a real app with a theme, cards, search, favourites and a detail screen.

**Start the day** on a new branch from `day2/start` (the commands are in [docs/git-workflow.md](../docs/git-workflow.md)):

```bash
git fetch origin
git checkout -b intern/anna-day2 origin/day2/start
git push -u origin intern/anna-day2
```

`day2/start` is the finished day 1 app with all of today's files already created. Each file has `TODO` comments where you write the code. **The number of a `TODO` is the number of the exercise below** (`TODO 4b` is step b of exercise 4). Open **View > Tool Windows > TODO** to see them all. The finished result is on `day2/solution`.

The libraries for today are already added (icons, ViewModel, navigation and the serialization plugin for the routes). Look at `gradle/libs.versions.toml` and `app/build.gradle.kts` once to see how a library gets into a project.

**Design reference:** open `design/index.html` in a browser (double-click it; see the README for other ways) and keep it next to Android Studio. Use its colours, text styles and spacing (switch on "Show redlines" to see the dp values).

Work in small steps and **run the app after every exercise**. The app compiles and runs at every step, also before you start.
When you are stuck: [cheat sheet](../CHEATSHEET.md), then `git diff origin/day2/solution -- <file>`.

## Warm-up quiz (5 minutes)

1. What is the difference between `val` and `var`?
2. What does `?.` do?
3. What does `filter { it.age > 18 }` return?
4. What is a data class good for?

## Your files today

| File | What it is | Exercises |
|---|---|---|
| `ui/theme/Theme.kt` | Colours of the app | 1 |
| `MainActivity.kt` | Starts the app, now very small | 1 |
| `ui/list/DestinationCard.kt` | One card in the list | 2, 4 |
| `ui/components/FlagPlaceholder.kt` | The coloured circle with the country code. **Finished**: read it as an example | 2 |
| `ui/list/DestinationListScreen.kt` | The list screen | 3, 4, 5, 8 |
| `ui/components/FavouriteButton.kt` | The heart | 4 |
| `ui/WanderlistApp.kt` | Holds the state, later the navigation | 4, 5, 6, 8 |
| `ui/list/DestinationsViewModel.kt` | `ListUiState` and the ViewModel | 5, 6 |
| `ui/detail/DestinationDetailScreen.kt` | The detail screen | 7 |

When you run the app at the start, you see the top bar "Wanderlist" and the day 1 text list. That is your starting point.

## Part 1: Your first composables (25 minutes)

### 1. Your own theme

1. `TODO 1a` in `Theme.kt`: pass `colorScheme = LightColors` to `MaterialTheme`.
2. `TODO 1b` in `MainActivity.kt`: use `WanderlistTheme { }` instead of `MaterialTheme { }`.

Run the app. What changed?

### 2. A card for one destination

`TODO 2` in `DestinationCard.kt`: a `Card` with a `Row`: the `FlagPlaceholder` on the left, then a `Column` with the name, the capital and the region.

- Open the **Split** view (top right of the editor) to see the `@Preview` at the bottom of the file. It updates while you type, no need to run the app.
- Play with `padding`, `Arrangement.spacedBy` and `Modifier.weight(1f)`.
- **Experiment:** in `FlagPlaceholder.kt`, swap the order of `.clip(CircleShape)` and `.background(...)`. What changes? Swap it back.

### 3. A list that scrolls

`TODO 3` in `DestinationListScreen.kt`: replace the `Column` with `forEach` by a `LazyColumn` of `DestinationCard`s. Give the items a `key`.

## Part 2: State (25 minutes)

### 4. A heart button that works

1. `TODO 4a`: build `FavouriteButton` (there is a preview with both states).
2. `TODO 4b`: put it on the right side of the card.
3. `TODO 4c`: tell each card whether it is a favourite, and pass the click on.
4. `TODO 4d` in `WanderlistApp.kt`: keep the favourites in `var favourites by remember { mutableStateOf(setOf<String>()) }` and toggle them on click.

Question to discuss: why is `FavouriteButton` not holding the state itself? (Look for "state hoisting" in the cheat sheet.)

### 5. Search and filter

1. `TODO 5a`: an `OutlinedTextField` above the list.
2. `TODO 5b`: a `FilterChip` "Favourites only".
3. `TODO 5c` in `DestinationsViewModel.kt`: `visibleDestinations` returns only what matches the search and the chip.
4. `TODO 5d`: show "No destinations found" when the list is empty.
5. `TODO 5e` in `WanderlistApp.kt`: remember `query` and `favouritesOnly`, like the favourites.

Rotate the emulator (or the phone). What happens to your state? Why?

## Part 3: ViewModel (20 minutes)

### 6. Move the state out of the screen

1. `TODO 6a`: read the example in `onQueryChange` and write it.
2. `TODO 6b` and `TODO 6c`: the other two functions, on your own.
3. `TODO 6d` in `WanderlistApp.kt`: delete your `remember` lines and use the ViewModel with `viewModel()` and `collectAsStateWithLifecycle()`.

The screen did not change at all in this exercise. That is the point of a **stateless** screen: it does not care who owns the state.

Rotate the device again. The state survives. Why does it now?

## Part 4: A second screen (25 minutes)

### 7. Detail screen

Build it with the preview at the bottom of `DestinationDetailScreen.kt`; you can see it before it is connected.

1. `TODO 7a`: the back arrow in the top bar.
2. `TODO 7b`: the flag and the details.
3. `TODO 7c`: the "Add to favourites" button.

### 8. Navigation

1. `TODO 8a`: the route `DetailRoute(val iso2: String)`. The routes are types, not strings, so the compiler checks them.
2. `TODO 8b`: a `NavHost` with `composable<ListRoute> { }` and `composable<DetailRoute> { }`. Read the argument with `backStackEntry.toRoute<DetailRoute>().iso2`.
3. `TODO 8c`: a click on a card calls `onDestinationClick(destination.iso2)`.
4. Check that the heart you press on the detail screen is also filled in the list.

## Stretch goals

- `TODO (stretch)` in `Theme.kt`: a dark colour scheme. Test it with the emulator's dark mode.
- Show the coordinates with one decimal.
- Sort the favourites to the top of the list.

## Commit

```bash
git add -A
git commit -m "Day 2: Compose UI, state and navigation"
git push
```

## Discussion questions (for the end of the session)

1. In your own words: what is state, and who should own it?
2. Why does Compose redraw only parts of the screen?
3. What would break if the ViewModel held a reference to a composable?

## Before day 3 (10 minutes)

Open these two links in a browser and look at the answers. Tomorrow we load this data into the app.

- <https://api.worldbank.org/v2/country?format=json&per_page=300>
- <https://api.open-meteo.com/v1/forecast?latitude=59.33&longitude=18.07&current=temperature_2m,weather_code>

Also check that the emulator or your phone has internet: open a web page in its browser.
