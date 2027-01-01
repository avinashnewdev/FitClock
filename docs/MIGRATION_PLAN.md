# FitClock Android Migration Plan

## Selection
- Target: Android only, explicitly selected in the user's request.
- App name: FitClock.
- Native stack: Kotlin + Jetpack Compose.
- Native output: `native/android/`.
- Work branch: `native-android/fitclock-v1`.
- No WebView, WebView2, Electron or embedded browser.

## Source of truth
- Main visual/behavior reference: `chronos_clock_v24.html`.
- Original brand assets: `fitclock-icon-v2.svg`, `fitclock-logo-light-v2.svg`, `fitclock-logo-dark-v2.svg`.
- Additional visual specification: user's FitClock mobile design brief in the task.
- All root-level source files remain read-only. The SVG files are copied byte-for-byte into `app/src/main/assets/brand/`.

## Scope boundary
The user-provided design brief says "visual design only: no functional logic". This milestone therefore builds a high-fidelity native Android UI prototype with interactive presentation states (navigation, segmented controls, preview switches, steppers, sliders and sheets). It does not claim production behavior for alarms, real timers, health sensors, Health Connect, notification scheduling, calendar storage, network weather, voice recognition or background services. These require a separately approved functional milestone.

The current target is Android mobile. The web/desktop deliverables mentioned in the long brief are not part of this Android-only repository task.

## Design tokens
- Light background: #ECEBE7
- Light surface: #F7F6F3
- Dark background: #121211
- Dark surface: #1C1C1B
- Primary text: #151515 (light) / #F3F2EE (dark)
- Secondary text: #8A8880 (light) / #7D7C77 (dark)
- Accent: #F2601F
- Card radius: 24 dp; controls: 16–18 dp; sheets: 32 dp.
- Typography target: Manrope; current HTML source references Manrope remotely, but no local font file is present. Native prototype uses Android SansSerif until a licensed Manrope font asset is supplied.

## Implementation sequence
1. Create an isolated native Android project and keep root HTML/SVG inputs unchanged.
2. Implement design tokens, onboarding, six-tab navigation and shared native components.
3. Implement Clock, Alarm, Timer, Stopwatch, Steps, Fitness, Calendar, Habits, Widgets and Settings screens.
4. Implement mobile sheets/dialog previews and dark theme.
5. Build, test, lint, inspect emulator screenshots and update the traceability matrix.
6. Keep real device-only and non-visual platform integrations as explicit blockers for a later functional phase.

## Build setup
- Android Gradle Plugin 9.5.3; Gradle 9.6.0; Kotlin Compose plugin 2.5.0. CI installs the exact SDK package `platforms;android-37.0` and Build Tools 36.0.0; compileSdkMinor is explicitly 0.
- JDK 17; compileSdk 37; targetSdk 36; minSdk 26.
- CI workflow: `.github/workflows/android-native.yml`.
