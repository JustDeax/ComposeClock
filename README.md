<!--suppress ALL -->
![license](https://badgen.net/static/license/Apache%202/gray)
![release](https://img.shields.io/github/v/release/JustDeax/ComposeClock.svg)
![minSdk](https://badgen.net/static/minSdk/26/yellow)

<div align="center">
  <img src="app/src/main/ic_launcher-playstore.png" alt="Compose Clock" width="128" height="128" />
  <h1>Compose Clock</h1>
  <h3>Material 3 Clock App for Android with top-tier and extensive functionality</h3>
  <a href="https://github.com/JustDeax/ComposeClock/releases/latest">
    <img alt="Get it on GitHub" src="https://i.ibb.co.com/16WW8Rm/get-it-on-github.png" width="200" />
  </a>
</div>

<p align="center">
  <img src="./metadata/en-US/images/phoneScreenshots/1.webp" height="350" />
  <img src="./metadata/en-US/images/phoneScreenshots/2.webp" height="350" />
  <img src="./metadata/en-US/images/phoneScreenshots/3.webp" height="350" />
  <img src="./metadata/en-US/images/phoneScreenshots/4.webp" height="350" />
  <img src="./metadata/en-US/images/phoneScreenshots/5.webp" height="350" />
  <img src="./metadata/en-US/images/phoneScreenshots/6.webp" height="350" />
  <img src="./metadata/en-US/images/phoneScreenshots/11.webp" height="350" />
</p>

Free, ad-free, open-source clock app built with Jetpack Compose and Material 3.

## Features

- [x] Alarms with one-time dates or weekday schedules, custom labels, snooze, and low-volume
  warnings
- [x] Countdown timer with quick `+1 min` extension, tap/hold controls on the time display, and
  saved presets
- [x] Stopwatch with lap tracking, countdown autostart, configurable tap-on-time action, and
  optional notification controls
- [x] Custom sounds, built-in tones, silent mode, vibration, and gradual volume increase for alarms
  and timers
- [x] Lock-screen ringing screen and a black OLED screensaver
- [x] Light, Dark, AMOLED, and Material You dynamic themes with custom colors and palette styles
- [x] Portrait and landscape layouts, custom start page, and keep-screen-on option
- [x] Available in English, German, Spanish, French, Kazakh, and Russian
- [ ] World Clock and Pomodoro mode *(coming soon)*

---

## Tech Stack

- **Kotlin**, Android SDK (`minSdk 26`, `targetSdk 37`), Gradle Kotlin DSL
- **Jetpack Compose**, **Material 3**, **MaterialKolor**, **SplashScreen**
- **MVVM**, **Coroutines**, **StateFlow**
- **DataStore Preferences**, **kotlinx.serialization**, **ComposeReorderable**
- **JUnit 4**, **MockK**, **Turbine**, R8 shrinking

## Code Overview

- **Alarms**
  ([AlarmScheduler.kt](app/src/main/java/com/justdeax/composeclock/alarm/AlarmScheduler.kt), [AlarmReceiver.kt](app/src/main/java/com/justdeax/composeclock/alarm/AlarmReceiver.kt), [AlarmService.kt](app/src/main/java/com/justdeax/composeclock/alarm/AlarmService.kt)):
  schedules exact alarms through `AlarmManager`, restores active alarms after a reboot, and warns
  the user when system alarm volume is low or muted.
- **Timer & Stopwatch**
  ([TimerService.kt](app/src/main/java/com/justdeax/composeclock/timer/TimerService.kt), [StopwatchService.kt](app/src/main/java/com/justdeax/composeclock/stopwatch/StopwatchService.kt), [TimerTextField.kt](app/src/main/java/com/justdeax/composeclock/timer/TimerTextField.kt)):
  run inside bound foreground services with live notifications. When notifications are turned off,
  the stopwatch saves its timestamps and laps in DataStore so state survives app restarts.
- **Sound & Time**
  ([SoundPlayManager.kt](app/src/main/java/com/justdeax/composeclock/util/SoundPlayManager.kt), [TimeF.kt](app/src/main/java/com/justdeax/composeclock/util/TimeF.kt)):
  handles looping alarm and timer audio, gradual volume fade-in, vibration, and 12/24-hour time
  formatting across all screens.
- **Storage & Startup**
  ([DataStoreManager.kt](app/src/main/java/com/justdeax/composeclock/data/DataStoreManager.kt), [SettingsViewModel.kt](app/src/main/java/com/justdeax/composeclock/data/SettingsViewModel.kt), [MainActivity.kt](app/src/main/java/com/justdeax/composeclock/activity/MainActivity.kt)):
  keeps app settings and user data (alarms, saved timers, stopwatch state) in separate DataStores so
  settings can be reset without losing data. The splash screen stays visible until the saved theme
  and start page are loaded.
- **UI & Permissions**
  ([MainScreen.kt](app/src/main/java/com/justdeax/composeclock/activity/MainScreen.kt), [Theme.kt](app/src/main/java/com/justdeax/composeclock/ui/Theme.kt), [PermissionDialog.kt](app/src/main/java/com/justdeax/composeclock/ui/dialog/PermissionDialog.kt)):
  adapts navigation between portrait (bottom bar) and landscape (side rail), builds Material 3 and
  AMOLED color schemes, and guides the user through required Android permissions.

```text
com.justdeax.composeclock
├── activity/     Main, Settings, Ringing, ScreenSaver activities & screens
├── alarm/        AlarmScheduler, AlarmReceiver, AlarmService, ViewModel, UI
├── timer/        TimerService, TimerViewModel, TimerTextField, UI
├── stopwatch/    StopwatchService, StopwatchViewModel, UI
├── worldclock/   WorldClockScreen (live local clock)
├── data/         DataStoreManager, SettingsViewModel, SettingsUtil
├── ui/           Theme, FloatingNavigation, animations, dialogs
├── util/         SoundPlayManager, SoundUtil, TimeF, ServiceIds
└── App.kt        Application class with shared DataStoreManager
```

## Build

Requires JDK 21+ and Android SDK (`compileSdk 37`).

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## License

Licensed under the [Apache License 2.0](LICENSE).
