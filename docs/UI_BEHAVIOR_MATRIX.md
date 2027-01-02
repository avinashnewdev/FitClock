# FitClock UI / Behavior Traceability Matrix

Status is a truthful implementation snapshot for the visual prototype, not production-feature certification.

| ID | Source requirement | Native implementation | Verification | Status |
|---|---|---|---|---|
| UI-001 | Welcome/setup toggles and widget style | `FitClockApp.kt: OnboardingScreen` | Compose UI launch test | Implemented; CI pending |
| UI-002 | Clock digital/analog and three face styles | `ClockScreen`, `ClockFace` | Manual screenshot comparison | Implemented; visual comparison pending |
| UI-003 | Favorites 2×2, alarm/timer/stopwatch/habits navigation | `ClockScreen`, `FavoriteTile` | Compose navigation test | Implemented; CI pending |
| UI-004 | Alarm cards, repeat day bars, switch and history | `AlarmScreen`, `AlarmCard` | UI review | Implemented as visual preview |
| UI-005 | Alarm add/edit sheet, tone, volume, fade, vibration, snooze, auto-stop | `PreviewSheet(alarm)` | UI review | Implemented as visual preview |
| UI-006 | Timer 60-tick dial, H:M:S steppers, presets and saved timers | `TimerScreen`, `TimerDial`, `StepperControl` | UI review | Implemented as visual preview |
| UI-007 | Stopwatch controls, lap list and saved result | `StopwatchScreen`, `LapRow` | UI review | Implemented as visual preview |
| UI-008 | Steps ring, metrics, walking/running and weekly/monthly charts | `StepsScreen`, `ProgressRing`, `MiniBars` | UI review | Implemented as visual preview |
| UI-009 | Body profile, workout selector/history/calories | `FitnessScreen` | UI review | Implemented as visual preview |
| UI-010 | Calendar month/day views, dots, events and event sheet | `CalendarScreen`, `PreviewSheet(event)` | UI review | Implemented as visual preview |
| UI-011 | Habit progress, 30-day grid, categories, streaks and actions | `HabitsScreen`, `HabitCard` | Compose navigation test | Implemented as visual preview |
| UI-012 | Widget previews, editor and Android home-screen widget installation | `WidgetsScreen`, `FitClockWidgetStyles`, `FitClockHomeWidgetProvider`, `FitClockWidgetConfigActivity`, `RemoteViews` layouts | JVM style mapping and timer-math tests + CI build; launcher/device placement test pending | Nine launcher style renderers and countdown controls in source; logic unit-tested; launcher acceptance pending |
| UI-013 | Settings, theme, accent, tools and data rows | `SettingsScreen` | Manual theme/UI check | Implemented as visual preview |
| UI-014 | Custom colour editor, confirmation, dropdown and toast surfaces | `PreviewSheet`, toast preview | UI review | Implemented as visual preview |
| UI-015 | Shared icon family, chips, switches, sliders and buttons | Reusable Compose components in `FitClockApp.kt` | Accessibility and screenshot review | Implemented; detailed states pending |
| UI-016 | Dark theme for every screen | `FitClockTheme.kt` + screen components | Light/dark screenshot pair | Implemented; screenshot review pending |
| UI-017 | Original FitClock icon and wordmark assets | Original SVG copies under `app/src/main/assets/brand/`; native Compose mark | Asset integrity comparison | Copied; in-app brand mark is native-drawn |

## Explicitly not certified by this matrix
Alarm scheduling, timer execution in background, stopwatch timekeeping, sensor/Health Connect data, notification delivery, calendar persistence, weather, voice, sleep tracking, network access, live step-sensor data, app data persistence and release signing are outside this milestone. Home-screen widget registration, nine style renderers and timer countdown controls are implemented in source; launcher placement and live-device verification are still pending. Timer completion notification/sound is not implemented.
