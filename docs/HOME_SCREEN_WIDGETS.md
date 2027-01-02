# FitClock Android Home-Screen Widgets

## What this adds

FitClock now declares a real Android App Widget provider and a widget configuration activity. These are launcher widgets rendered by Android through `RemoteViews`; they are not just cards drawn inside the FitClock app.

The Widgets screen contains an **Add to home screen** action. On launchers that support widget pinning, Android opens the normal placement/confirmation flow. If the launcher does not support in-app pinning, the app directs the user to the launcher's widget picker.

## Available widget styles

| Style | Home-screen behavior | Data source |
|---|---|---|
| Digital clock | Large live time with date and FitClock label | Android `TextClock` and device date |
| Minimal clock | Time and date with a reduced layout | Android `TextClock` and device date |
| Analog clock | Native analog dial, date and FitClock label | Android `AnalogClock` |
| Next alarm | Displays the next system alarm time/date or “No upcoming alarm” | Android `AlarmManager.getNextAlarmClock()` |
| Battery | Displays battery percentage when the platform reports it | Android `BatteryManager` |
| Steps setup | Explains that step tracking is not connected and opens FitClock when tapped | No fabricated step data |

Each installed widget keeps its own style and Warm Light / Graphite appearance preference. Tapping a widget opens FitClock.

## Refresh behavior

- `TextClock` handles its own time display.
- The provider refreshes on time, date, time-zone and next-alarm changes.
- It refreshes again after device reboot and app replacement.
- Android's widget update interval is set to 30 minutes, which is used for periodic values such as battery percentage.
- Widget settings are saved per widget ID and removed when that widget is deleted.

## What is still not implemented

- Live step counting and Health Connect integration.
- A working background timer widget.
- Custom flip and Roman-numeral launcher widget layouts.
- Per-widget accent/font/radius controls from the in-app preview editor.
- Verified launcher screenshots, resizing behavior and physical-device acceptance.

The corresponding in-app previews may exist before their launcher implementation. The configuration activity lists only styles currently wired to the native widget provider.

## Device acceptance checklist

1. Install a debug APK on a physical Android device or emulator with a supported launcher.
2. Open FitClock → Widgets → **Add to home screen**.
3. Complete the launcher confirmation, select each available widget style and add it.
4. Check time/date changes, next-alarm changes, battery display and light/dark styling.
5. Resize a widget, restart the device and confirm the installed widget returns.
6. Tap each widget and confirm FitClock opens.
7. Confirm the Steps setup tile does not display a fabricated count.

CI can compile the provider, configuration activity, XML metadata and test APK, but the checklist above still requires launcher/device execution.
