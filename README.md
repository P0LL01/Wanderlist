# Wanderlist

A modern Android travel discovery and trip-planning app built in **100% Kotlin** and **Jetpack Compose** with **Material 3**. Browse countries around the world, check live capital weather and interactive maps, bookmark favourites, write travel notes, and organize multi-country trips—even offline.

---

## Features

- **White-Label Product Flavors (`ocean` & `sunset`):** Two distinct editions built from one shared codebase (`src/main`), with compile-time overrides for Material 3 light/dark color palettes, corner radii, taglines, and variable font weights (`400`–`900`). Distinct `applicationIdSuffix` values allow both apps to install side by side on the same device.
- **Discovery, Search & Gestures:** Real-time country search, Light/Dark theme switching, pull-to-refresh, "Favourites only" filtering, and double-tap card favouriting that pins bookmarked destinations to the top of the list.
- **"Surprise Me" Destination Picker:** Picks a random destination and pre-selects the next one so the **Another one** button previews the upcoming country's flag before you tap.
- **Live Weather & Interactive Maps:** Displays real-time capital forecasts from **Open-Meteo** mapped to custom weather condition icons, alongside an embedded interactive **OpenStreetMap** (`osmdroid`) card using custom Esri World Street tiles for clean English capital labels with no API key required.
- **Personal Notes & Multi-Country Trips:** Save travel notes per destination and group countries into custom trips, persisted locally with **Room**.
- **Offline-First Resilience:** Seamlessly falls back to cached Room and DataStore data whenever the device is offline (`IOException`) or an upstream service returns a `503` error.
- **Localization:** Externalized string resources supporting both **English** and **Greek**.

---

## Screenshots

| Ocean Edition | Sunset Edition | Detail Screen (Overview) | Detail Screen (Map & Region) |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/WanderlistOcean.jpg" width="200" alt="Wanderlist Ocean Edition" /> | <img src="screenshots/WanderlistSunset.png" width="200" alt="Wanderlist Sunset Edition" /> | <img src="screenshots/DetailScreen.png" width="200" alt="Destination Detail Overview" /> | <img src="screenshots/DetailScreen2.jpg" width="200" alt="Destination Detail Map" /> |
---

## Architecture & Tech Stack

Wanderlist follows **MVVM + Repository pattern** with **Unidirectional Data Flow (UDF)**:

- **UI Layer (`ui/`):** Stateless Jetpack Compose screens and reusable components driven by immutable UI models (`StateFlow<ListUiState>` for persistent screen state, Kotlin `Channel` for one-time toast events, and sealed interfaces for `LoadState` / `WeatherUiState`).
- **Navigation (`WanderlistApp.kt`):** Centralized Compose `NavHost` routing via lightweight `iso2` country codes.
- **Networking (`data/remote/`):** **Ktor** (`OkHttp` engine + `kotlinx.serialization`) querying the [World Bank API](https://datahelpdesk.worldbank.org/) for country metadata and [Open-Meteo](https://open-meteo.com/) for live weather, guarded by defensive DTO mapping (`CountryDto.toDestinationOrNull()`) that drops malformed or invalid-coordinate records at the boundary.
- **Local Persistence (`data/local/`):**
    - **Room** for structured, relational data (cached destinations, travel notes, and trips).
    - **Jetpack DataStore** for lightweight reactive state (favourite ISO2 codes and last-sync timestamps).
- **Dependency Wiring (`WanderlistApplication.kt`):** Explicit constructor injection across ViewModel factories, repository, API client, and local storage for transparency and fast JVM testability.

### Project Structure

```text
app/src/
├── main/        # Shared Compose UI, ViewModels, Room, DataStore, Ktor API, strings (EN & EL)
├── ocean/       # Ocean edition overrides (Edition.kt colors, dimens, tagline, brand font)
├── sunset/      # Sunset edition overrides (Edition.kt colors, dimens, tagline, brand font)
└── test/        # 52 fast JVM unit tests (DTO boundary checks, offline & 503 fallback tests)
```

### Libraries Used

| Category | Tools |
| :--- | :--- |
| Language & UI | Kotlin, Jetpack Compose, Material 3, Compose Navigation |
| Concurrency | Kotlin Coroutines, `StateFlow`, `Channel` |
| Networking | Ktor Client (`OkHttp`), `kotlinx.serialization` |
| Storage | Room, Jetpack DataStore |
| Maps & Media | `osmdroid` (`AndroidView` + Esri World Street tiles), Coil |
| Testing | JUnit, Ktor `MockEngine`, fake DAOs |

---

## Getting Started

### Prerequisites

- Android Studio (Ladybug or newer recommended)
- JDK 17+
- Android SDK installed (no API keys required)

### Clone & Run

```bash
git clone [https://github.com/P0LL01/Wanderlist.git](https://github.com/P0LL01/Wanderlist.git)
cd Wanderlist
```

Open the project in Android Studio, select either **`oceanDebug`** or **`sunsetDebug`** from the **Build Variants** panel, and click **Run**—or build directly from the terminal:

```bash
# Install the Ocean edition
./gradlew installOceanDebug

# Install the Sunset edition
./gradlew installSunsetDebug
```

### Run Unit Tests

All 52 unit tests run directly on the JVM (no emulator needed) across both product flavors:

```bash
./gradlew testOceanDebugUnitTest testSunsetDebugUnitTest
```
