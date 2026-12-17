# Wanderlist design specification

The visual reference for building the app is **[`design/index.html`](../design/index.html)**: clone the repository and open the file **in a browser** (in Bitbucket it only shows source code; see the README for how to open it). It shows every colour, text style, spacing value, component and screen of the final app, light and dark, with redlines that show the padding and gaps. **1 dp = 1 CSS pixel** at 100% zoom, so you can measure on screen.

This document is the same information as plain tables, to read next to the code. The design describes the app of branch `day3/solution`, plus the day 6 parts (the note, trips and "Also in …", see [Day 6: my travel](#day-6-my-travel)). Values are taken from the code, so design and code agree. Anything not set in `Theme.kt` is a Material 3 default.

The day 6 parts are drawn in the same baseline colours, Roboto and default corners as the rest. The app itself uses the colours, font and corners of its edition (day 5: `Edition.kt` and `dimens.xml`), so on the phone they look a little different. The layout, sizes and colour **roles** are the same.

## What is in `design/index.html`

| Section | Content |
|---|---|
| Colour | All colour tokens, light and dark, with hex values and Compose names |
| Typography | The text styles with live samples |
| Spacing and shape | Spacing scale, corner radii, elevation, fixed sizes |
| Components | Destination card, favourite button, flag, search field, filter chip, top app bar, buttons, weather card, loading / error / empty. At real size, with redlines |
| Screens | List, loading, error, empty favourites, detail (with favourite, with weather error); dark list and detail |
| Day 6: my travel | Note card, "Add to trip" button, "Also in …" row, trip card, floating action button, dialogs, top app bars. Screens: detail with my travel, note dialog, add to trip, My trips (with trips, empty, new trip); dark detail and My trips |
| Assets and data | Flag URL, APIs, icons, every text in the app |

Tick **Show redlines** at the top of the page: pink areas are padding, blue areas are the space between items.

## Colour tokens → `MaterialTheme.colorScheme`

Set in `Theme.kt` (marked **set**) or Material 3 baseline default.

| Token | Light | Dark | Compose | Used for |
|---|---|---|---|---|
| `primary` | `#00695C` | `#80CBC4` | `colorScheme.primary` (**set**) | Button, progress indicator, text button, focused field. Day 6: ticked checkbox |
| `onPrimary` | `#FFFFFF` | `#00382F` | `colorScheme.onPrimary` (**set**) | Text on primary button |
| `primaryContainer` | `#B2DFDB` | `#004D40` | `colorScheme.primaryContainer` (**set**) | Flag background while the image loads |
| `onPrimaryContainer` | `#00201C` | `#B2DFDB` | `colorScheme.onPrimaryContainer` (**set**) | Content on primaryContainer |
| `secondary` | `#E65100` | `#FFAB91` | `colorScheme.secondary` (**set**) | Favourite heart (on) |
| `secondaryContainer` | `#FFE0B2` | `#4E2C0A` | `colorScheme.secondaryContainer` (**set**) | Selected chip, tonal button |
| `onSecondaryContainer` | `#3E1F00` | `#FFE0B2` | `colorScheme.onSecondaryContainer` (**set**) | Text on secondaryContainer |
| `background` | `#FEF7FF` | `#141218` | `colorScheme.background` | Screen background |
| `surface` | `#FEF7FF` | `#141218` | `colorScheme.surface` | Top app bar |
| `onSurface` | `#1D1B20` | `#E6E0E9` | `colorScheme.onSurface` | Default text, back arrow |
| `onSurfaceVariant` | `#49454F` | `#CAC4D0` | `colorScheme.onSurfaceVariant` | Region text, heart (off), search label, chip label. Day 6: "No note yet", "Edited …", "Destinations: n", "Add to trip" content |
| `surfaceContainerHighest` | `#E6E0E9` | `#36343B` | `colorScheme.surfaceContainerHighest` | Card container (destination, weather) |
| `outline` | `#79747E` | `#938F99` | `colorScheme.outline` | Search field border |
| `outlineVariant` | `#CAC4D0` | `#49454F` | `colorScheme.outlineVariant` | Unselected chip border. Day 6: "Add to trip" border |
| `tertiary` | `#7D5260` | `#EFB8C8` | `colorScheme.tertiary` | Floating action buttons ("Surprise me", "New trip"). The accent colour of the edition |
| `onTertiary` | `#FFFFFF` | `#492532` | `colorScheme.onTertiary` | Icon and text on the floating action button |
| `surfaceContainerHigh` | `#ECE6F0` | `#2B2930` | `colorScheme.surfaceContainerHigh` | Dialog container (day 5 and 6) |

## Type scale → `MaterialTheme.typography` (`Typography()` defaults, Roboto)

| Style | Size / line height (sp) | Weight | Letter spacing | Compose | Used for |
|---|---|---|---|---|---|
| `displaySmall` | 36 / 44 | Regular | 0 | `typography.displaySmall` | Temperature |
| `headlineMedium` | 28 / 36 | Regular | 0 | `typography.headlineMedium` | Country name (detail) |
| `headlineSmall` | 24 / 32 | Regular | 0 | `typography.headlineSmall` | Dialog title (day 5 and 6) |
| `titleLarge` | 22 / 28 | Regular | 0 | `typography.titleLarge` | Top app bar title |
| `titleMedium` | 16 / 24 | Medium | 0.15 | `typography.titleMedium` | Card name, "Capital: …". Day 6: trip name |
| `bodyLarge` | 16 / 24 | Regular | 0.5 | `typography.bodyLarge` | Default `Text`, error / empty text, weather description, search label. Day 6: note text, trip names in "Add to trip" |
| `bodyMedium` | 14 / 20 | Regular | 0.25 | `typography.bodyMedium` | Card capital, region (detail) |
| `bodySmall` | 12 / 16 | Regular | 0.4 | `typography.bodySmall` | Card region, lat/lon. Day 6: "Destinations: n" |
| `labelLarge` | 14 / 20 | Medium | 0.1 | `typography.labelLarge` | Buttons, chip, "Weather in the capital". Day 6: "My note", "Also in …" |
| `labelMedium` | 12 / 16 | Medium | 0.5 | `typography.labelMedium` | Day 6: "Edited 26 Nov 2026, 14:05" under the note |
| `labelSmall` | 11 / 16 | Medium | 0.5 | `typography.labelSmall` | Day 6: country names under the flags of "Also in …" |

## Spacing → `dp`

| Token | Value | Compose | Where |
|---|---|---|---|
| `4 dp` | 4 | `4.dp` | Card end padding (next to the heart) |
| `8 dp` | 8 | `8.dp` | Search field vertical padding, detail column gap |
| `12 dp` | 12 | `12.dp` | Card vertical padding, gap between cards |
| `16 dp` | 16 | `16.dp` | Screen margins, list content padding, card start padding, gap flag ↔ text, chip horizontal padding |
| `24 dp` | 24 | `24.dp` | Detail screen padding |
| `32 dp` | 32 | `32.dp` | Error and empty state padding |
| `88 dp` | 88 | `88.dp` | Day 5 and 6: bottom padding of a list under a floating action button |

## Sizing: what fills, what wraps, what is fixed

**Sizes are results, not values to type in.** A number like "84 dp" is what the layout produces with the default font on a 412 dp wide screen. In code you choose *how an element sizes itself* (fill the width, wrap its content, a minimum) and the padding, and the content decides the rest. Text size follows the user's font setting, so anything that holds text must be able to grow. In Compose **wrap content is the default**: you get it by setting no size modifier at all. Never write `height(40.dp)` on a button or `width(380.dp)` on a card.

| Element | Width | Height | Compose |
|---|---|---|---|
| Screen content | fills the screen | fills the remaining space | `Scaffold` content with `Modifier.padding(innerPadding)` |
| Top app bar | fills the width | 64 dp, set by the component. Do not set it | `TopAppBar(...)` |
| Destination card | **fill max width** (the list adds 16 dp on each side) | **wrap content**: 12 + tallest child + 12 (about 84 dp at the default font, more with a long region or a big font) | `Card(onClick, Modifier.fillMaxWidth())` |
| Flag | **fixed** 48 dp (list), 120 dp (detail) | same (circle) | `Modifier.size(48.dp)` |
| Favourite button | fixed 48 dp (touch target) | fixed 48 dp | `IconButton` (default size) |
| Icon | fixed 24 dp | fixed 24 dp | `Icon` (default size) |
| Search field | **fill max width** inside 16 dp horizontal padding | **wrap content, minimum 56 dp** | `OutlinedTextField(Modifier.fillMaxWidth())` |
| Filter chip | **wrap content** | **wrap content, minimum 32 dp** (48 dp touch area) | `FilterChip(...)` (default size) |
| Button | **wrap content**; the detail button is **fill max width** | **wrap content, minimum 40 dp**: grows with the label and the font | `Button(...)`, `FilledTonalButton(...)` (default size) |
| Weather card | **fill max width** of the detail content | **wrap content**: 16 + content + 16 (about 120 dp) | `Card(Modifier.fillMaxWidth())` |
| Progress indicator | fixed 48 dp (default) | fixed 48 dp | `CircularProgressIndicator()` |
| Error and empty state | **fill max size**, content centred | **fill max size**, 32 dp padding | `Modifier.fillMaxSize().padding(32.dp)` |
| Detail content | **fill max size**, 24 dp padding, centred. Day 6: **scrolls** | | `Column(Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).padding(24.dp))` |
| Note card (day 6) | **fill max width** | **wrap content**: 16 + texts + button + 16 | `Card(Modifier.fillMaxWidth()) { Column(Modifier.fillMaxWidth().padding(16.dp)) }` |
| "Add to trip" button (day 6) | **fill max width** | **wrap content, minimum 40 dp** | `OutlinedButton(modifier = Modifier.fillMaxWidth())` |
| Region item (day 6) | **fixed 72 dp** | **wrap content**: flag 48 + name (max 2 lines) | `Column(Modifier.width(72.dp))` in a `LazyRow` |
| Trip card (day 6) | **fill max width** | **wrap content**: 8 + name row + flags + 16 | `Card(Modifier.fillMaxWidth())` |
| Dialog (day 5 and 6) | **wrap content** between 280 and 560 dp, about 320 dp on a phone. Do not set a width | **wrap content** | `AlertDialog(...)` (default size) |
| Floating action button (day 5 and 6) | **wrap content** | **wrap content, minimum 56 dp** | `ExtendedFloatingActionButton(...)` in the `Scaffold` slot |

Try it in [`design/index.html`](../design/index.html): the **Font scale** and **Screen width** sliders at the top show every component growing and stretching.

## Shapes → `MaterialTheme.shapes`

| Token | Value | Compose | Where |
|---|---|---|---|
| `4` | 4 | `shapes.extraSmall` | Search field (`OutlinedTextField`) |
| `8` | 8 | `shapes.small` | Filter chip |
| `12` | 12 | `shapes.medium` | Cards (also the note and trip cards) |
| `16` | 16 | `shapes.large` | Floating action button |
| `28` | 28 | `shapes.extraLarge` | Dialogs |
| `full` | 100 | `CircleShape` / fully rounded | Flag image, buttons |

## Elevation

All surfaces are flat: cards (filled), top app bar, buttons use `0.dp` elevation. Separation comes from tonal colour (`surfaceContainerHighest`), not shadows.
Two exceptions, both Material defaults (day 5 and 6): the floating action button (6 dp) and dialogs, which sit over a scrim (black, 32%).

## Component → composable

| Component | Compose |
|---|---|
| Top App Bar (List / Detail) | `TopAppBar(title = …, navigationIcon = …)` |
| Search Field | `OutlinedTextField(label, leadingIcon = Icons.Filled.Search, singleLine = true)` |
| Filter Chip | `FilterChip(selected, label)` |
| Destination Card | `Card(onClick, Modifier.fillMaxWidth())` { `Row` { `FlagImage`, `Column(Modifier.weight(1f))`, `FavouriteButton` } } |
| Favourite Button | `IconButton` with `Icons.Filled.Favorite` / `FavoriteBorder` |
| Flag Image | `AsyncImage` (Coil), `CircleShape`, `ContentScale.Crop`; URL `https://flagcdn.com/w320/{iso2 lowercase}.png` |
| Loading | `CircularProgressIndicator()` centred |
| Error | `Column(Modifier.fillMaxSize().padding(32.dp))` with `Text` + `Button("Retry")`, centred |
| Empty | `Box(Modifier.fillMaxSize().padding(32.dp))` with a centred `Text` |
| Weather card | `Card(Modifier.fillMaxWidth())` { `Column` (centred, padding 16dp) } |
| Note card (day 6) | `Card(Modifier.fillMaxWidth())` { `Column(Modifier.fillMaxWidth().padding(16.dp))` { "My note", note or "No note yet", "Edited …", `TextButton(Modifier.align(Alignment.End))` } } |
| "Add to trip" (day 6) | `OutlinedButton(Modifier.fillMaxWidth())` { `Icon(Icons.Filled.Place, Modifier.padding(end = 8.dp))`, `Text` } |
| Also in … (day 6) | `Column` { `Text(labelLarge)`, `LazyRow(spacedBy(12.dp), contentPadding = PaddingValues(vertical = 8.dp))` { `Column(Modifier.width(72.dp))` { `FlagImage`, `Text(labelSmall, maxLines = 2)` } } } |
| Trip card (day 6) | `Card(Modifier.fillMaxWidth())` { `Column(padding start 16, top 8, end 4, bottom 16)` { `Row` { names `Column(Modifier.weight(1f))`, `IconButton(Edit)`, `IconButton(Delete)` }, `LazyRow(spacedBy(8.dp))` of 40 dp flags } } |
| Floating action button | `ExtendedFloatingActionButton(containerColor = tertiary, contentColor = onTertiary, icon, text)` |
| Dialogs (day 6) | `AlertDialog(title, text, confirmButton, dismissButton)`. Trip name: `OutlinedTextField(singleLine = true)`, Save `enabled = name.isNotBlank()`. Note: `OutlinedTextField(minLines = 3)`. Add to trip: a `Row(Modifier.clickable)` { `Checkbox`, `Text` } per trip |

## Day 6: my travel

Your own data from the Room database. The screens are finished on `day6/start`.

| Relation | On screen |
|---|---|
| One-to-one: a destination and its note | Note card on the detail screen |
| One-to-many: a region and its destinations | "Also in {region}" row on the detail screen |
| Many-to-many: trips and destinations | "Add to trip" on the detail screen, the "My trips" screen |

### Detail screen, below the favourite button

| From the top | Spacing | Style |
|---|---|---|
| Favourite button (day 2) | 16 below it (the 8 dp column gap + 8 dp top padding of the section) | |
| Note card | 16 | Card 12, padding 16. "My note" `labelLarge` → 8 → note `bodyLarge` → 4 → "Edited …" `labelMedium` `onSurfaceVariant` → text button at the end |
| "Add to trip" / "In trips: n" | 16 | `OutlinedButton`, full width, border `outlineVariant`, content `onSurfaceVariant`, `Icons.Filled.Place` |
| "Also in {region}" | | `labelLarge`, then flags of 48 dp in items of 72 dp, gap 12. Hidden when the region has no other destination |

The texts inside the cards are start-aligned; the rest of the detail column stays centred. The whole column scrolls.

### My trips screen

| Part | Spec |
|---|---|
| Top app bar | Back arrow, "My trips", text button "Delete all" in `actions` (only when there are trips; asks "Delete all trips?" first) |
| List | `LazyColumn`, content padding 16 (bottom 88), gap 12, newest trip first |
| Trip card | Name `titleMedium`, "Destinations: n" `bodySmall` `onSurfaceVariant`, rename and delete `IconButton`s. Flags 40 dp, gap 8; tap a flag to open the destination. No destinations: "Add destinations from their detail page." `bodyMedium` `onSurfaceVariant` |
| Empty | "No trips yet.\nTap New trip to plan one." centred, padding 32 |
| Button | `ExtendedFloatingActionButton` "New trip" with `Icons.Filled.Add`, `tertiary` |
| List top bar | A 48 dp `IconButton` with `Icons.Filled.Place` ("My trips") in `actions`, before the theme switch |

### Dialogs

| Dialog | Content | Buttons |
|---|---|---|
| New trip / Rename trip | `OutlinedTextField`, label "Name of the trip", one line | Cancel, Save (disabled while the name is empty) |
| My note | `OutlinedTextField`, 3 lines minimum, placeholder "What do you want to remember?" | Delete (only when there is a note), Cancel, Save |
| Add to trip | One row per trip: `Checkbox` + name `bodyLarge`, the whole row clickable. No trips: "No trips yet. Create one in My trips (the pin at the top of the list)." | Close (ticking saves at once) |
| Delete all trips? | | Cancel, Delete all |

### Icons (day 6)

`Icons.Filled.Place` (My trips, Add to trip), `Icons.Filled.Add` (New trip), `Icons.Filled.Edit` ("Rename trip"), `Icons.Filled.Delete` ("Delete trip"). All 24 dp, from `material-icons-core`.
