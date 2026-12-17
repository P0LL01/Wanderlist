# Day 4: Polish

Goal: make the app feel finished: a dark theme the user can pick, Greek texts, small animations and a message when you add a favourite.

**Start the day** on a new branch from `day4/start` (the commands are in [docs/git-workflow.md](../docs/git-workflow.md)):

```bash
git fetch origin
git checkout -b intern/anna-day4 origin/day4/start
git push -u origin intern/anna-day4
```

`day4/start` is the finished day 3 app with all of today's files already created. **The number of a `TODO` is the number of the exercise below** (`TODO 3b` is step b of exercise 3). Open **View > Tool Windows > TODO** to see them all. The finished result is on `day4/solution`.

The exercises are split into **core** (everyone) and **stretch** (when you are fast). Stretch `TODO`s give fewer hints on purpose.
No new libraries today: everything is in Compose, Android and DataStore already.
The app compiles and runs at every step, except for a moment in exercise 1 between `TODO 1e` and `1g` (you add a parameter and then pass it). If you fall behind, take the step from the solution and go on: `git diff origin/day4/solution -- <file>`.

## Warm-up quiz (5 minutes)

1. What does `dataStore.data` return, and why is it a `Flow`?
2. Why do we rethrow `CancellationException`?
3. What is the difference between `StateFlow` and a normal variable in a ViewModel?

## What is new in the project

| File | What it is | Exercises |
|---|---|---|
| `data/local/Stores.kt` | New: `SettingsStore`, saves the theme choice | 1 |
| `WanderlistApplication.kt` | Creates the `SettingsStore`. **Finished**: read it | - |
| `ui/theme/ThemeViewModel.kt` | New: holds the theme choice for the whole app | 1 |
| `ui/list/DestinationListScreen.kt` | The switch in the top bar, texts | 1, 2, 5 |
| `ui/WanderlistApp.kt` | Passes the theme on, shows the toast | 1, 4 |
| `MainActivity.kt` | Uses the saved theme | 1, 7 |
| `res/values/strings.xml` | All texts of the app, in English | 2, 5 |
| `res/values-el/strings.xml` | New: the same texts in Greek | 2, 5 |
| `res/drawable/ic_dark_mode.xml`, `ic_light_mode.xml` | New: the moon and sun icons for the switch. **Finished** | 1 |
| `ui/components/FavouriteButton.kt` | The heart: texts and animation | 2, 3, 6 |
| `ui/components/FlagImage.kt`, `StatusMessages.kt` | Texts | 2 |
| `ui/detail/DestinationDetailScreen.kt` | Texts, animated button | 2, 3, 5 |
| `ui/list/DestinationsViewModel.kt` | The "favourite added / removed" events | 4, 5 |
| `model/Weather.kt` | Weather descriptions as resources | 5 |

## Core

### 1. Light or dark, your choice (30 minutes)

On day 2 the app learned to follow the phone's dark mode. Now the user picks, and the app remembers it after a restart.
The choice is saved with DataStore, like the favourites: `true` = dark, `false` = light, `null` = not picked yet (then we follow the phone).

1. `TODO 1a` and `1b` in `Stores.kt`: `SettingsStore` reads the choice as a `Flow<Boolean?>` and saves it with `setDarkTheme`.
2. `TODO 1c` in `ThemeViewModel.kt`: collect the saved choice into `_darkTheme`. Look at the `init` of `DestinationsViewModel`: it is the same pattern.
3. `TODO 1d`: `onDarkThemeChange` saves the new choice.
4. `TODO 1e` in `DestinationListScreen.kt`: two new parameters and a `Switch` in the top bar's `actions`, with a label ("Dark" or "Light") and a moon or sun icon in the switch's circle (`thumbContent`).
5. `TODO 1f` in `WanderlistApp.kt`: take the same two parameters and pass them to the list screen.
6. `TODO 1g` in `MainActivity.kt`: create the `ThemeViewModel`, decide `darkTheme` and give it to `WanderlistTheme` and `WanderlistApp`.
7. Test: switch to dark, **kill the app**, start it again. It must still be dark. Then change the phone's dark mode: what happens now, and why?

Discuss: why is the theme a separate ViewModel, created in `MainActivity`, and not part of `DestinationsViewModel`?

### 2. Γεια σου! Greek texts (30 minutes)

All texts are written directly in the code (`Text("Retry")`). To translate them, they move to **resource files**: `res/values/strings.xml` has the default (English) texts, `res/values-el/strings.xml` the Greek ones (`el` = Greek). Android picks the file that matches the phone's language.

1. `TODO 2a` in `res/values/strings.xml`: add all the strings. The names are listed in the `TODO`.
2. `TODO 2b`: replace each text in the code with `stringResource(R.string.name)`. The search field in `DestinationListScreen.kt` is already done as an example. There is a `TODO 2b` in every file with texts: use the TODO window.
   - With an argument: `stringResource(R.string.capital_label, destination.capital)` fills in `%1$s`.
   - Import `com.etraveli.wanderlist.R` (your app's `R`, not `android.R`).
3. `TODO 2c` in `res/values-el/strings.xml`: translate every string. Same names, Greek text.
4. Test it in two ways:
   - **Preview**: at the bottom of `StatusMessages.kt`, write a small preview of `ErrorMessage` with `@Preview(locale = "el", showBackground = true)`. The "Retry" button shows in Greek without running the app.
   - **Phone**: **Settings > System > Languages**, add Ελληνικά and drag it to the top. Open the app. (Set it back afterwards!)

Questions: The country names stay in English. Why? Where do they come from? What happens with a string you forgot to translate?

### 3. Animate the heart (15 minutes)

Now the heart jumps from grey to orange. With `animateColorAsState`, Compose moves the colour step by step to the new value, with no extra code when the state changes.

1. `TODO 3a` in `FavouriteButton.kt`: animate the tint of the heart. It works in the list and everywhere else the button is used.
2. `TODO 3b` in `DestinationDetailScreen.kt`: give the "Add to favourites" button a strong colour when the destination is a favourite, and animate both colours.
3. Play with the `animationSpec`: `tween(durationMillis = 2000)`, `spring()`. Tip: **Settings > Developer options > Animator duration scale** on the phone slows down all animations.

Question: you did not write "start the animation" anywhere. What starts it?

### 4. A toast for favourites (20 minutes)

When the user adds or removes a favourite, show a short message: "Sweden added to favourites" or "Sweden removed from favourites".
A toast is not **state** (something that is true until it changes) but an **event** (something that happens once). If it were in `ListUiState`, it would show again after every rotation. So the ViewModel sends it through a `Channel`, and the UI collects it once. The two kinds of event are a `sealed interface FavouriteEvent` with `Added` and `Removed`, ready at the top of `DestinationsViewModel.kt`.

1. `TODO 4a` in `DestinationsViewModel.kt`: the `Channel` and the public `favouriteEvents` Flow.
2. `TODO 4b`: in `onToggleFavourite`, send `FavouriteEvent.Added` or `FavouriteEvent.Removed` with the name of the destination.
3. `TODO 4c` in `WanderlistApp.kt`: collect the events in a `LaunchedEffect`, pick the text with a `when`, and show a `Toast`.
4. Test: add and remove a favourite in the list and on the detail screen. Switch the phone to Greek: the toasts are in Greek too.

## Stretch

### 5. Translate the rest

Two texts are still English:

1. `TODO 5a`: the error message comes from the ViewModel, and a ViewModel has no `Context` to read `strings.xml`. Let it say *which* string with an `@StringRes Int`, and let the screen turn it into text.
2. `TODO 5b` in `Weather.kt`: the weather descriptions. Same idea: `weatherDescription` returns `R.string.weather_...`.

### 6. Make the heart pop

`TODO 6` in `FavouriteButton.kt`: besides the colour, let the filled heart grow a little with a bouncy `spring`. Try different `dampingRatio` and `stiffness` values.

### 7. The status bar

`TODO 7` in `MainActivity.kt`: pick dark in the app while the phone is light. Look at the clock and battery icons at the top. Fix them so they follow the app's theme.

## Wrap-up

- Show your neighbour the app in Greek and in dark mode.
- Commit and push: `git add -A && git commit -m "Day 4: theme switch, Greek texts, animations and toast" && git push`.

## Discussion questions

1. State or event: the search text, "loading failed", "favourite removed", the selected theme. Which is which?
2. Why should a ViewModel not hold a `Context` (or an `Activity`)?
3. What else would you need to support a language that is written right to left, like Arabic?

## Where to go next

| Topic | Why |
|---|---|
| Per-app language | Let the user pick the language inside the app (`AppCompatDelegate.setApplicationLocales`) |
| Plurals | "1 favourite" and "3 favourites": `<plurals>` and `pluralStringResource` |
| `AnimatedVisibility`, `AnimatedContent`, `animateContentSize` | Animate things that appear, change or grow |
| Snackbar | A message inside the app, with an action like "Undo" |
| `stateIn` | A shorter way to turn a `Flow` into a `StateFlow` in a ViewModel |
| Material 3 dynamic colour | Colours taken from the user's wallpaper (Android 12+) |
