# FitClock Android Known Limitations

1. This branch is a visual-only prototype per the user-provided brief. Controls that alter a preview do not schedule system alarms, track real workouts, persist habits, or invoke Android health/sensor APIs.
2. The HTML references Manrope through a remote Google Fonts stylesheet, but no local font file is provided in the source repository. Native code currently uses Android SansSerif as a safe fallback; exact typography parity is not verified.
3. The HTML contains 14 original screen sections and browser integrations. This Android visual prototype prioritises the brief's 11 mobile screen groups; browser-specific world clock and weather/network behavior are not functionally ported.
4. Tablet adaptive layouts and web/desktop layouts are not part of the explicitly selected Android mobile target in this task.
5. No Android SDK, Gradle installation or emulator is available in the current execution container. CI build/test results and emulator screenshot evidence remain pending.
6. Physical-device acceptance, TalkBack review, runtime permission flow, battery/background behavior, release signing and Play packaging are not performed.
