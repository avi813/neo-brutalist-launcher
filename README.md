# MONOLITH LAUNCHER

Neo-brutalist, monochromatic Android home-screen launcher built with Kotlin and Jetpack Compose (minSdk 26, targetSdk 35).

## Build & Install

1. Open the `MonolithLauncher` directory in Android Studio (Ladybug or newer) with JDK 17, or build from the command line using Gradle 8.11+:
   ```bash
   gradle assembleDebug
   # or release build
   gradle assembleRelease --no-daemon
   ```
2. Install the generated APK from `app/build/outputs/apk/` onto an Android 8.0+ device.
3. Open **CFG** -> **SET DEFAULT LAUNCHER** to assign MONOLITH as your default Home app.

## Project Structure

- `app/src/main/java/com/monolith/launcher/data/` — Models, DataStore settings, Open-Meteo weather, CalendarContract, BatteryReceiver, and LauncherApps/PackageChangeReceiver repositories.
- `app/src/main/java/com/monolith/launcher/ui/theme/` — Strict monochrome palette (`#EDE8DF` / `#111111` + single accent), bundled `Anton` and `Roboto Mono` typography, and mechanical motion tokens.
- `app/src/main/java/com/monolith/launcher/ui/components/` — Custom neo-brutalist primitives (zero Material 3 widgets): `BrutalistBox`, `BrutalistButton`, `BrutalistToggle`, `BrutalistRadioGroup`, `BrutalistStepSlider`, `BrutalistDropdown`, `BrutalistDialog`, `BrutalistContextSheet`, geometric Canvas glyphs, and tiled paper grain texture.
- `app/src/main/java/com/monolith/launcher/ui/widgets/` — `ClockWidget`, `WeatherWidget`, `CalendarWidget`, and `BatteryWidget`.
- `app/src/main/java/com/monolith/launcher/ui/home/` — Modular single-screen `HomeScreen` and `HomeViewModel`.
- `app/src/main/java/com/monolith/launcher/ui/drawer/` — `AppDrawerOverlay` with geometric clip-path reveal, search inversion, A–Z index rail, and app actions.
- `app/src/main/java/com/monolith/launcher/ui/settings/` — Dedicated full-screen `SettingsScreen` and `SettingsViewModel`.
