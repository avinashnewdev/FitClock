# FitClock — Native Android

This is the Android-native implementation workspace. The original root-level HTML and SVG assets remain unchanged.

- Framework: Kotlin + Jetpack Compose (native Android UI; no WebView).
- Visual source: the user-provided FitClock design brief, supported by the existing HTML reference.
- Baseline: 390 × 844 dp, warm-grey surfaces, restrained orange accent, light/dark themes.
- Milestone: visual UI prototype plus native Android home-screen widgets (digital/minimal/analog/Roman/flip-style, configurable countdown timer, next alarm, battery and steps setup state).
- Not implemented: real in-app alarm scheduling, the full in-app timer/alarm services, timer completion sound/notification, live step sensors/Health Connect, notifications, weather/network integrations, calendar persistence, widget designer accent/font/radius options, physical-device widget acceptance, or release signing. The Timer launcher widget remains preview-only.

Open this directory as an Android Gradle project in Android Studio.
