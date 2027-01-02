<!-- FitClock branded project README. The logo and icon below are the original v2 SVG assets. -->

<p align="center">
  <img src="./fitclock-icon-v2.svg" width="112" alt="FitClock app icon" />
</p>

<h1 align="center">FitClock</h1>
<p align="center"><strong>Clock · Fitness · Habits</strong></p>
<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="./fitclock-logo-dark-v2.svg" />
    <img src="./fitclock-logo-light-v2.svg" width="560" alt="FitClock — Clock, Fitness, Habits" />
  </picture>
</p>

<p align="center">
  <a href="https://github.com/avinashnewdev/FitClock/pull/1">Native Android development PR</a>
  ·
  <a href="https://github.com/avinashnewdev/FitClock/actions/workflows/android-native.yml">Android CI</a>
  ·
  <a href="./design/DESIGN_SYSTEM.md">Design system</a>
</p>

---

**FitClock** brings time tools, daily movement and habit tracking together in one calm, minimal interface. This repository preserves the original HTML reference and brand artwork and contains a native Android implementation workspace built with **Kotlin + Jetpack Compose**.

> **Current milestone: Native Android visual prototype with real launcher-widget support in source — runtime acceptance pending.** The interface screens and preview interactions are present. Digital, minimal, analog, Roman-numeral analog and flip-style digital widgets, a configurable Timer countdown, plus system next-alarm, battery and clearly labelled step-tracking setup widgets, are implemented through Android App Widgets. Production in-app alarm scheduling, full in-app timer execution and completion alerts, live step sensors/Health Connect, persistent app data and other device services are still separate implementation work.

## Native Android build

<details open>
<summary><strong>Build status and debug APK</strong></summary>

The latest verified timer-widget build milestone completed successfully (the current per-widget appearance designer expansion is awaiting its own CI result):

- [Android CI run #35 — successful](https://github.com/avinashnewdev/FitClock/actions/runs/53259370926)
- [Download the `fitclock-debug-apk` artifact](https://github.com/avinashnewdev/FitClock/actions/runs/53259370926) — open the run and download the artifact from its **Artifacts** section.
- Artifact size: 18,279,125 bytes (approximately 18.28 MB).
- Artifact SHA-256: `a1f253db5e90aae0086f95f3cda9c5f7495485c2e84aa649375dadf8db483f24`.
- The artifact expires on **16 January 2027** (05:52 UTC).

Run #35 passed resource processing, Kotlin compilation, the JVM unit-test task, lint, debug APK assembly and Android test APK compilation. The current per-widget designer update adds accent, corner radius, clock typography and date-visibility controls and is awaiting CI. Instrumentation tests have **not** been executed on an emulator or physical device. This is a debug build, not a signed production release.

</details>

## What is included

### Android visual screens

| Screen | Included visual elements |
|---|---|
| Onboarding | Welcome card, setup switches and widget-style selection |
| Clock | Digital and analog clock modes, three analog-face options, 2×2 favorites and next alarm |
| Alarm | Alarm cards, repeat-day bars, enable switches, history and add/edit sheet preview |
| Timer | 60-tick dial, orange arc, H:M:S steppers, presets and saved timers |
| Stopwatch | Time display, Start/Lap/Stop/Reset preview controls, lap and saved-result lists |
| Steps | Progress ring, steps, distance, calories, activity minutes and sample charts |
| Fitness | Body profile, BMI, workout selection, history and weekly calorie chart |
| Calendar | Month grid, event dots, selected day, event list and event-sheet preview |
| Habits | Daily progress, 30-day status grid, categories, streaks and habit cards |
| Widgets | Nine in-app style previews; nine launcher styles wired: digital, minimal, analog, Roman analog, flip-style digital, timer countdown, next alarm, battery and steps setup state |
| Settings | Light/dark appearance, accent, tools, preferences and data actions |
| Shared UI | Cards, chips, segmented controls, switches, sliders, steppers, dropdown, toast and modal/bottom-sheet previews |

The six main mobile navigation areas are Clock, Calendar, Fitness, Habits, Widgets and Settings. Alarm, Timer and Stopwatch are opened from Clock; Steps is opened from Fitness. On the Widgets screen, **Add to home screen** asks a supported Android launcher to pin a widget; the selected gallery style is passed into the success callback and preselected in the widget configuration screen. Each widget can save its own Warm Light/Graphite theme, Orange/Blue/Green/Violet accent, Soft/Classic/Round corner radius, Small/Medium/Large clock text and date visibility. The next-alarm tile reads Android’s system next-alarm setting. The Timer widget has a per-widget 1–180 minute duration plus Start/Pause/Resume/Reset controls. Its completion refresh is inexact and may be delayed by power saving; it has no completion sound, vibration or notification yet. Timer duration clamp, remaining-time math and display formatting have JVM unit tests. The step widget deliberately says tracking is not connected rather than showing a fake step count.

### Design and brand files

- [Design system and component tokens](./design/DESIGN_SYSTEM.md)
- [Design tokens JSON](./design/tokens.json)
- [Icon sheet SVG](./design/icon-sheet.svg)
- [Logo sheet SVG](./design/logo-sheet.svg)
- [Favicon preview sheet SVG](./design/favicon-sheet.svg)
- [Brand asset guide](./design/ASSET_SHEET.md)
- Original [icon SVG](./fitclock-icon-v2.svg), [light logo SVG](./fitclock-logo-light-v2.svg) and [dark logo SVG](./fitclock-logo-dark-v2.svg)

The three original SVG files are also copied byte-for-byte into `native/android/app/src/main/assets/brand/`. The original root assets and HTML reference are retained unchanged.

## Repository layout

```text
FitClock/
├── README.md
├── chronos_clock_v24.html          # Original visual/behavior reference
├── fitclock-icon-v2.svg            # Original app icon
├── fitclock-logo-light-v2.svg      # Original light wordmark
├── fitclock-logo-dark-v2.svg       # Original dark wordmark
├── native/
│   └── android/                    # Kotlin + Jetpack Compose project
│       ├── app/
│       │   └── src/
│       │       ├── main/
│       │       │   ├── java/       # Native screens, theme, widget provider and config activity
│       │       │   ├── res/        # Android manifest, launcher icon and RemoteViews widget layouts
│       │       │   └── assets/     # Original FitClock SVG copies
│       │       ├── test/           # JVM widget style-mapping tests
│       │       └── androidTest/    # Compose UI smoke tests
│       ├── gradle/
│       ├── gradlew
│       └── gradlew.bat
├── design/                         # Tokens, design system and SVG sheets
├── docs/                           # Specification, migration plan and UI matrix
├── reports/                        # Milestone and verification report
└── .github/workflows/
    └── android-native.yml           # Android build/lint/package workflow
```

## Build it locally

### Requirements

- Android Studio with Android SDK installed.
- JDK 17.
- Android SDK Platform **37.0** and Android Build Tools **36.0.0**.
- Internet access for the first Gradle dependency download.

### Open in Android Studio

1. Clone the native development branch:

   ```bash
   git clone --branch native-android/fitclock-v1 https://github.com/avinashnewdev/FitClock.git
   ```

2. In Android Studio, choose **Open** and select the `native/android/` directory.
3. Allow Gradle sync to complete.
4. Select the `app` run configuration and launch it on an Android emulator or connected device.

### Build from a terminal

From the `native/android/` directory:

**Windows PowerShell**

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
```

**macOS / Linux**

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
```

The debug APK is generated at:

```text
native/android/app/build/outputs/apk/debug/app-debug.apk
```

To install a locally built APK with Android Debug Bridge:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Android home-screen widgets

The app registers an Android `AppWidgetProvider` and uses a mutable success callback to open its configuration activity after the launcher accepts a pin request. The selected preview style is preselected in the configuration activity. The widget uses platform `RemoteViews`: `TextClock` updates digital and flip-style displays, `AnalogClock` supplies analog hands, a Roman-numeral overlay creates the classic dial, `Chronometer` renders the Timer countdown, Android `AlarmManager` supplies the next scheduled alarm and an inexact Timer completion refresh, and `BatteryManager` supplies the battery percentage. Each placed widget has its own style, light/dark preference, accent colour, corner radius, clock text size and date visibility. Timer completion does not yet ring or post a notification. The widget refreshes on time/date/time-zone and next-alarm changes, after reboot/app replacement, and through the platform 30-minute periodic update. Tap a widget to open FitClock. The step style is a setup-state placeholder until real sensor/Health Connect step data is implemented.

See [home-screen widget implementation notes](./docs/HOME_SCREEN_WIDGETS.md).

## Design direction

The Android visual prototype follows the supplied FitClock design brief:

| Token | Light | Dark |
|---|---|---|
| Background | `#ECEBE7` | `#121211` |
| Surface | `#F7F6F3` | `#1C1C1B` |
| Primary text | `#151515` | `#F3F2EE` |
| Secondary text | `#8A8880` | `#7D7C77` |
| Accent | `#F2601F` | `#F2601F` |

Cards use 22–24 dp corners, buttons 18 dp and sheets 32 dp top corners. Manrope is the preferred font in the design specification; because a local font file was not present in the supplied repository, the Android prototype currently uses the platform SansSerif fallback.

## Scope and what remains

This milestone is a **visual prototype**, not a claim that every feature in the HTML/browser reference is already a functioning native service.

| Area | Current state |
|---|---|
| Native screen layouts and preview controls | Implemented in source |
| Light and dark themes | Implemented in source |
| Debug APK build and lint | CI passed for the recorded source commit |
| Runtime emulator navigation and screenshots | Pending |
| Real in-app alarm scheduling and in-app Timer screen execution | Not implemented in this visual milestone |
| Real step counting, sensors and Health Connect | Not implemented in this visual milestone |
| Notification delivery and persistent app data | Not implemented in this visual milestone |
| Android launcher widget framework, pin/configuration flow and nine style renderers | Implemented in source; launcher/device acceptance pending |
| Home-screen timer countdown with per-widget duration and controls | Implemented in source; Doze, reset and completion behavior need device acceptance |
| Per-widget accent, radius, font size, date visibility and theme controls | Implemented in configuration source; launcher/device appearance verification pending |
| Live step sensor/Health Connect data inside the step widget | Not implemented; widget shows setup-needed state |
| Exact timer completion sound/notification and production in-app alarm/timer services | Not implemented in this visual milestone |
| Widget preview-to-config style mapping JVM tests and private timer receiver registration test | Added; latest CI pending |
| TalkBack, launcher placement/resize/reboot acceptance, device tests and release signing | Pending |
| Web desktop/tablet application | Design-reference scope only; not implemented in this Android project |

See [known limitations](./docs/KNOWN_LIMITATIONS.md), [UI traceability matrix](./docs/UI_BEHAVIOR_MATRIX.md), [migration plan](./docs/MIGRATION_PLAN.md) and [milestone report](./reports/FINAL_COMPLETION_REPORT.md).

## Development status

Native work is isolated on [`native-android/fitclock-v1`](https://github.com/avinashnewdev/FitClock/tree/native-android/fitclock-v1) and submitted as [Draft PR #1](https://github.com/avinashnewdev/FitClock/pull/1). It has not been merged into `main`.

Generated APKs are published as GitHub Actions artifacts rather than committed into the source tree. A release APK/AAB should be added to GitHub Releases only after functional implementation, emulator/device acceptance, permission and accessibility checks, and release signing are complete.

---

<p align="center">
  <sub>FitClock · CLOCK - FITNESS - HABITS · Version 1.0 visual prototype</sub>
</p>
