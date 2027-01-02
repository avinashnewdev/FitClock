# FitClock Android Known Limitations

1. Most app screens remain a visual prototype. The home-screen widget framework has working Android time, next-system-alarm and battery data, plus a per-widget countdown timer with Start/Pause/Reset controls. This does not make the in-app alarm, timer screen, stopwatch, workout or habit previews into production services.
2. The HTML references Manrope through a remote Google Fonts stylesheet, but no local font file is provided in the source repository. Native code currently uses Android SansSerif as a safe fallback; exact typography parity is not verified.
3. The HTML contains 14 original screen sections and browser integrations. This Android visual prototype prioritises the brief's 11 mobile screen groups; browser-specific world clock and weather/network behavior are not functionally ported.
4. Tablet adaptive layouts and web/desktop layouts are not part of the explicitly selected Android mobile target in this task.
5. No Android SDK, Gradle installation or emulator is available in the current execution container. CI has verified compilation, lint and debug packaging on the first widget milestone; latest style-selection tests are pending CI. Launcher screenshots and device acceptance remain pending.
6. The Steps home-screen widget intentionally shows a setup-needed state. Live step counts require the separate sensor/Health Connect implementation.
7. Android pin flow and configuration callback are implemented in source. Launcher pinning, resize behavior, widget screenshots, TalkBack review, physical-device acceptance, release signing and Play packaging are not yet verified.
8. The Flip launcher style is a live flip-inspired digital panel, not an animated mechanical flip clock. The Timer launcher widget displays and controls a countdown, but completion has no sound, vibration or notification; its inexact AlarmManager refresh may be delayed in power-saving modes. The in-app Timer screen remains a visual preview.
