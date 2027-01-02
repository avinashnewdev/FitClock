# FitClock Android Home-Screen Widgets

## What this adds

FitClock now declares a real Android App Widget provider and a widget configuration activity. These are launcher widgets rendered by Android through `RemoteViews`; they are not just cards drawn inside the FitClock app.

The Widgets screen contains an **Add to home screen** action. On launchers that support widget pinning, Android opens its placement/confirmation flow. When pinning succeeds, the supplied success callback opens FitClock's configuration activity and carries the selected preview style into it. This is required because Android does not automatically open the provider's configuration activity for a `requestPinAppWidget()` request. If the launcher does not support in-app pinning, the app directs the user to the launcher's widget picker; provider metadata also declares the configuration activity for the manual picker flow.

## Available widget styles

| Style | Home-screen behavior | Data source |
|---|---|---|
| Digital clock | Large live time with date and FitClock label | Android `TextClock` and device date |
| Minimal clock | Time and date with a reduced layout | Android `TextClock` and device date |
| Analog clock | Native analog dial, date and FitClock label | Android `AnalogClock` |
| Roman analog | Analog hands with XII / III / VI / IX numeral overlay | Android `AnalogClock` with native `RemoteViews` text overlays |
| Flip-style digital | Live digital time in a dark flip-inspired display panel | Android `TextClock`; no mechanical flip animation |
| Timer countdown | Configurable 1–180 minute countdown with Start/Pause/Reset buttons | Android `Chronometer` plus an inexact `AlarmManager` completion refresh |

| Next alarm | Displays the next system alarm time/date or “No upcoming alarm” | Android `AlarmManager.getNextAlarmClock()` |
| Battery | Displays battery percentage when the platform reports it | Android `BatteryManager` |
| Steps setup | Explains that step tracking is not connected and opens FitClock when tapped | No fabricated step data |

Each installed widget keeps its own style, Warm Light / Graphite theme, Orange/Blue/Green/Violet accent, Soft/Classic/Round corner radius, Small/Medium/Large clock text and date visibility. These options are saved per widget ID. Tapping a widget opens FitClock.

## Refresh behavior

- `TextClock` handles its own time display.
- The provider refreshes on time, date, time-zone and next-alarm changes.
- It refreshes again after device reboot and app replacement.
- Android's widget update interval is set to 30 minutes, which is used for periodic values such as battery percentage.
- Widget settings are saved per widget ID and removed when that widget is deleted.

## What is still not implemented

- Live step counting and Health Connect integration.
- A mechanical page-flip animation (the Flip style is a live flip-inspired digital panel).
- Automatic adaptive sizing based on launcher grid; the launcher host controls actual widget dimensions. The font-size option changes clock text scale.
- A completion sound, vibration or notification for the Timer widget. The countdown display works, but the inexact completion refresh can be delayed by power-saving modes.
- Exact timer completion scheduling; this version does not request the user's Alarms & reminders special access.
- Verified launcher screenshots, resizing behavior and physical-device acceptance.

The in-app gallery and configuration activity share a tested label-to-style mapping; the Timer style is a functional widget countdown, while the separate in-app Timer screen remains a visual prototype.

## Device acceptance checklist

1. Install a debug APK on a physical Android device or emulator with a supported launcher.
2. Open FitClock → Widgets → **Add to home screen**.
3. Complete the launcher confirmation, check that the style selected in FitClock is preselected in the configuration screen, then save the widget.
4. Check time/date changes, next-alarm changes, battery display and light/dark styling.
5. In the configuration activity, try all four accent colours, three corner radii and three clock text sizes; toggle date visibility and switch between Warm Light and Graphite. Confirm each setting is independent per widget.
6. Add the Timer widget, choose a duration, then test Start, Pause, Resume and Reset. Confirm countdown display and completion refresh; do not expect a sound or notification.
7. Resize a widget, restart the device and confirm the installed widget returns.
8. Tap each widget and confirm FitClock opens.
9. Confirm the Steps setup tile does not display a fabricated count.

CI can compile the provider, configuration activity, XML metadata and test APK, but the checklist above still requires launcher/device execution.
