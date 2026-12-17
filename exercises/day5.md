# Day 5: A real product

Goal: show the user how fresh the data is, add a "Surprise me" button that opens a dialog, pull the list down to refresh it, and build two editions of the app with their own look from the same code.

**Start the day** on a new branch from `day5/start` (the commands are in [docs/git-workflow.md](../docs/git-workflow.md)):

```bash
git fetch origin
git checkout -b intern/anna-day5 origin/day5/start
git push -u origin intern/anna-day5
```

`day5/start` is the finished day 4 app with all of today's files already created. **The number of a `TODO` is the number of the exercise below** (`TODO 3b` is step b of exercise 3). Open **View > Tool Windows > TODO** to see them all. The finished result is on `day5/solution`.

The exercises are split into **core** (everyone) and **stretch** (when you are fast). Stretch `TODO`s give fewer hints on purpose.
No new libraries today. The two fonts for exercise 3 are already in the project.
The app compiles and runs at every step, except for a moment in exercise 1 between `TODO 1b` and `1c` (you add a parameter and then pass it). If you fall behind, take the step from the solution and go on: `git diff origin/day5/solution -- <file>`.

## Warm-up quiz (5 minutes)

1. State or event: which one is a toast, and which one is the selected theme?
2. Why does a ViewModel give the screen an `@StringRes Int` and not the text itself?
3. What is in `res/values-el/`, and how does Android decide to use it?

## What is new in the project

| File | What it is | Exercises |
|---|---|---|
| `data/local/Stores.kt` | `DestinationsCache` also saves *when* it saved the list | 1 |
| `data/DestinationRepository.kt` | Passes the time on | 1 |
| `ui/list/DestinationsViewModel.kt` | The time, the surprise destination, refreshing | 1, 2, 4, 5 |
| `ui/list/LastUpdated.kt` | New: turns the time into text like "24 Nov 2026, 14:05" | 1 |
| `ui/list/SurpriseDialog.kt` | New: the dialog with one random destination | 2 |
| `ui/list/DestinationListScreen.kt` | The "last updated" text, the FAB, the dialog, the tagline, pull-to-refresh | 1, 2, 3, 4 |
| `ui/WanderlistApp.kt` | Passes the new ViewModel functions to the list screen. **Finished** | - |
| `res/values/strings.xml`, `res/values-el/strings.xml` | New texts | 1, 2 |
| `res/drawable/ic_surprise.xml` | New: the gift icon for the FAB. **Finished** | 2 |
| `app/build.gradle.kts` | The two editions (product flavors) | 3 |
| `ui/theme/Theme.kt` | Colours, corners and font come from the edition | 3, 7 |
| `src/ocean/...` | New: everything that is only in the Ocean edition. **Finished**: read it as an example | 3 |
| `src/sunset/...` | New: everything that is only in the Sunset edition | 3 |
| `res/values/dimens.xml` | New: the default corner size. **Finished** | 3 |
| `ui/components/FlagImage.kt` | The shape of the flag | 6 |

## Core

### 1. "Updated 14:05" (35 minutes)

Since day 3 the app shows the saved list when there is no internet. But the user cannot tell if the list is from a minute ago or from last month. Now the app remembers **when** it downloaded the list and shows it.

We save the time as a number: **milliseconds since 1 January 1970 (UTC)**, which is what `System.currentTimeMillis()` returns. Not as text like "14:05": text cannot be compared or sorted, and it would stay in the language and time zone it was saved in. The screen turns the number into text, every time it draws.

1. `TODO 1a` in `Stores.kt`: a `longPreferencesKey` for the time, and `savedAt`, a `Flow<Long?>` that reads it (`null` = nothing saved yet).
2. `TODO 1b`: `write` gets a second parameter `savedAtMillis: Long` and saves it **in the same `edit { }`** as the list. Then the list and its time can never disagree.
3. `TODO 1c` in `AppDestinationRepository.kt`: pass `System.currentTimeMillis()` to `write`, and offer `val lastUpdated = cache.savedAt` to the ViewModel.
4. `TODO 1d` in `DestinationsViewModel.kt`: collect `repository.lastUpdated` into `lastUpdatedMillis`. It is the same pattern as the favourites in `init`.
5. `TODO 1e` in `LastUpdated.kt`: `formatLastUpdated` turns the number into text with `java.time`. Add the string `last_updated` to both `strings.xml` files.
6. `TODO 1f` in `DestinationListScreen.kt`: show `LastUpdatedText` on the right of the "Favourites only" chip.
7. Test:
   - Start the app online: you see the time of now.
   - Turn on **airplane mode**, kill the app, start it again: the list is there, with the **old** time. Why does the time not change? (Look at `getDestinations()`: which line does not run when the internet fails?)
   - Switch the phone to Greek: the date is written the Greek way.
   - The previews at the bottom of `LastUpdated.kt` show English and Greek next to each other.

Questions: The first time you run today's app, there is no time yet, even though there is a saved list. Why? What does the app show then?

### 2. Surprise me! (30 minutes)

A **floating action button** (FAB) is the round button that floats over the content, bottom right. It is for the most important action on a screen. Ours picks a random destination and shows it in a **dialog**.

Is the dialog state or an event? Rotate the phone while a dialog is open: it must still be there, with the same destination. So it is **state**: `surprise: Destination?` in `ListUiState`. `null` = no dialog. (Compare with the toast from day 4: it must **not** come back after a rotation.)

1. `TODO 2a` in `DestinationsViewModel.kt`: `onSurpriseMe` puts a random destination in `surprise`, `onDismissSurprise` puts `null`. Pick from `visibleDestinations`, so the search and "Favourites only" still count. Tip: `randomOrNull()`.
2. `TODO 2b` in `SurpriseDialog.kt`: an `AlertDialog` with the flag as the icon, the name as the title, the capital, region and coordinates as the text, and three buttons: **Open**, **Another one** and **Close**. Add the strings (the names are in the `TODO`). The preview at the bottom shows it while you build it.
3. `TODO 2c` in `DestinationListScreen.kt`: an `ExtendedFloatingActionButton` in the Scaffold's `floatingActionButton` slot, with the gift icon `R.drawable.ic_surprise` and the text "Surprise me". Give it the accent colour of the edition, `tertiary`, so it stands out from the cards. Show it only when the list is loaded and not empty.
4. `TODO 2d`: when `state.surprise` is not null, show the `SurpriseDialog`. "Open" closes the dialog and opens the detail screen.
5. `TODO 2e`: scroll to the bottom of the list. The FAB covers the last card. Give the `LazyColumn` more space at the bottom.
6. Test: open the dialog, then **rotate the phone**. Open the detail screen from the dialog and go back: the dialog must be gone. Search "por", then press the FAB a few times.

Question: the dialog has no "isOpen" variable. How does Compose know when to show it and when to hide it?

### 3. Two editions: Ocean and Sunset (40 minutes)

Big apps are often built in more than one version from the same code: a free and a paid version, one per brand, one for testing. In Gradle these are **product flavors**. Each flavor gets its own folder next to `src/main`:

- **Resources** (`res/...`) in `src/sunset` **replace** the ones in `src/main` with the same name. You only write what is different.
- A resource can also live **only** in the flavors, once in each, with the same name. The code asks for `R.string.edition_tagline` and gets the text of the edition it was built as. It works together with languages too: `src/sunset/res/values-el/` has the Greek text of Sunset.
- **Kotlin code** can **not** be replaced. A class that is in `src/main` and in a flavor is a "duplicate class" error. So code that is different lives **only** in the flavors, once in each, with the same names.

Today the two editions differ in five things:

| | Ocean | Sunset |
|---|---|---|
| App name | Wanderlist Ocean | Wanderlist Sunset |
| Tagline under the name | Find your next shore | Chase the golden hour |
| Colours | Blue and coral on a light sky blue | Olive green, brick red and teal on a pale green |
| Corners | Soft, 24 dp | Sharp, 4 dp |
| Font | Comfortaa, round | Literata, with serifs |

The Ocean edition is finished in `src/ocean`: read it as an example. You complete Sunset and connect both to the theme.

1. `TODO 3a` in `app/build.gradle.kts`: remove the `//` in front of the `flavorDimensions` and `productFlavors` block. Press **Sync Now**. Then open **View > Tool Windows > Build Variants** and pick `oceanDebug`. Run the app: it looks like yesterday, but the title says "Wanderlist Ocean". Now pick `sunsetDebug`: the title still says "Wanderlist".
2. `TODO 3b` in `src/sunset/res/values/strings.xml`: give Sunset its name. Run `sunsetDebug` again.
3. `TODO 3c`: a tagline under the app name in the top bar.
   - In `DestinationListScreen.kt`, the title becomes a `Column` with two texts: the app name, and `stringResource(R.string.edition_tagline)` in a small style.
   - `edition_tagline` is not in `src/main` at all. Ocean has it in `src/ocean/res/values/strings.xml` and `values-el/strings.xml`. Add it to the same two files in `src/sunset` ("Chase the golden hour", "Κυνήγα τη χρυσή ώρα").
   - Run both editions, also with the phone in Greek: four different texts from one line of code.
   - Try it: delete the tagline from `src/sunset/res/values/strings.xml` and build `sunsetDebug`. What does the error say? Does `oceanDebug` still build? Put it back.
4. `TODO 3d` in `Theme.kt`: use `EditionLightColors` and `EditionDarkColors` from `Edition.kt` and delete the old colours. Then `TODO 3d` in `src/sunset/.../Edition.kt`: the backgrounds are ready, put in the other Sunset colours (they are in the `TODO`). Each colour in Ocean's `Edition.kt` has a comment that says where the app uses it.
5. `TODO 3e` in `Theme.kt`: give `MaterialTheme` `shapes` made from `dimensionResource(R.dimen.corner_radius)`. Then `TODO 3e` in `src/sunset/res/values/dimens.xml`: make the corners sharp.
6. `TODO 3f` in `Theme.kt`: the font `R.font.brand_font` for all texts. The file is in `src/ocean/res/font` **and** in `src/sunset/res/font`: same name, a different font.
7. Install both editions (pick each one in **Build Variants** and press Run). You now have **two apps** on the phone. Open both, side by side, in light and dark.

Questions:
- Your favourites are not the same in the two apps. Why? (Hint: `applicationIdSuffix`. What does the phone use to tell apps apart?)
- In **Build Variants**, switch between `oceanDebug` and `sunsetDebug` and look at a preview, for example in `SurpriseDialog.kt`. What changes?
- `app_name` is in `src/main` **and** in the editions, `edition_tagline` only in the editions. When is each way the right one?
- Why did the texts need no Kotlin file per edition, but the colours did?

### 4. Pull to refresh (20 minutes)

Pull the list down to load it again. While it loads, the list stays on the screen with a small spinner on top. That is different from `LoadState.Loading`, which replaces the whole list with a big spinner. So it needs its own flag: `isRefreshing` in `ListUiState`.

1. `TODO 4a` in `DestinationsViewModel.kt`: `refresh()` sets `isRefreshing` to `true`, loads the list like `load()` does, and in the end sets it back to `false`. If it fails, the old list stays. Tip: `finally { }` runs in both cases.
2. `TODO 4b` in `DestinationListScreen.kt`: put the list in a `PullToRefreshBox`.
3. Test:
   - Pull the list down: the time from exercise 1 changes.
   - Turn on **airplane mode** and pull again: the spinner shows, then the list and the time stay as they were. Is that what the user should see? What would be better?

## Stretch

### 5. Never the same twice

`TODO 5` in `DestinationsViewModel.kt`: "Another one" sometimes shows the same destination again. Make it pick a different one (unless only one is left).

### 6. The flag shape of an edition

`TODO 6` in `FlagImage.kt`: the flags are always round. Let each edition decide: add `val EditionFlagShape: Shape` to both `Edition.kt` files (round for Ocean, a rectangle with small corners for Sunset), and use it in `FlagImage`.

### 7. Medium and bold

`TODO 7` in `Theme.kt`: titles are "medium" and some texts "bold", but our font family has only one weight. Both font files are **variable fonts**: one file that can draw every weight. Add a `Font(...)` for `FontWeight.Medium` and one for `FontWeight.Bold`, each with `variationSettings = FontVariation.Settings(FontVariation.weight(500))` (or 700). Compare the detail screen before and after.

## Wrap-up

- Show your neighbour both editions, in light and dark, and in Greek.
- Commit and push: `git add -A && git commit -m "Day 5: last updated, surprise dialog, two editions and pull to refresh" && git push`.

## Discussion questions

1. Why do we save a number like `1795000000000` and not a text like `"18 Nov 2026, 13:06"`? (They are the same moment, in Greek time.)
2. State or event: the open dialog, "refresh failed", the random destination, the edition.
3. What else could two flavors change? Think of the logo, the web address of a server, a feature that is only in a paid version.
4. A tester installs `oceanDebug` and `sunsetDebug` on one phone. Why can that be useful?

## Where to go next

| Topic | Why |
|---|---|
| `buildConfigField` | A different value in the **code** per flavor, for example the web address of a test server |
| Build types | `debug` and `release`: signing, shrinking the app with R8 |
| Per-flavor app icons | `src/<flavor>/res/mipmap-*`: each edition with its own icon on the home screen |
| `DateUtils.getRelativeTimeSpanString` | "5 minutes ago" instead of a date |
| `ModalBottomSheet` | A sheet from the bottom of the screen, instead of a dialog |
| Snackbar | A message inside the app, with an action like "Undo" |
| Unit tests | `formatLastUpdated` and `visibleDestinations` are plain functions: easy to test |
