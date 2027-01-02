package com.avinash.fitclock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FitClockWidgetStylesTest {
    @Test
    fun mapsEveryImplementedLauncherPreview() {
        assertEquals(FitClockHomeWidgetProvider.STYLE_DIGITAL, FitClockWidgetStyles.fromPreviewLabel("Digital"))
        assertEquals(FitClockHomeWidgetProvider.STYLE_MINIMAL, FitClockWidgetStyles.fromPreviewLabel("Minimal"))
        assertEquals(FitClockHomeWidgetProvider.STYLE_ANALOG, FitClockWidgetStyles.fromPreviewLabel("Analog"))
        assertEquals(FitClockHomeWidgetProvider.STYLE_FLIP, FitClockWidgetStyles.fromPreviewLabel("Flip"))
        assertEquals(FitClockHomeWidgetProvider.STYLE_ROMAN, FitClockWidgetStyles.fromPreviewLabel("Roman"))
        assertEquals(FitClockHomeWidgetProvider.STYLE_TIMER, FitClockWidgetStyles.fromPreviewLabel("Timer"))
        assertEquals(FitClockHomeWidgetProvider.STYLE_STEPS, FitClockWidgetStyles.fromPreviewLabel("Steps"))
        assertEquals(FitClockHomeWidgetProvider.STYLE_NEXT_ALARM, FitClockWidgetStyles.fromPreviewLabel("Next alarm"))
        assertEquals(FitClockHomeWidgetProvider.STYLE_BATTERY, FitClockWidgetStyles.fromPreviewLabel("Battery"))
    }

    @Test
    fun unknownPreviewIsNotSilentlyConvertedToDigital() {
        assertNull(FitClockWidgetStyles.fromPreviewLabel("Unknown"))
    }

    @Test
    fun timerDurationIsBoundedToOneMinuteThroughThreeHours() {
        assertEquals(60_000L, FitClockTimerMath.clampDurationMillis(-5L))
        assertEquals(60_000L, FitClockTimerMath.clampDurationMillis(1L))
        assertEquals(90_000L, FitClockTimerMath.clampDurationMillis(90_000L))
        assertEquals(10_800_000L, FitClockTimerMath.clampDurationMillis(Long.MAX_VALUE))
    }

    @Test
    fun remainingTimeNeverBecomesNegative() {
        assertEquals(5_000L, FitClockTimerMath.remainingMillis(15_000L, 10_000L))
        assertEquals(0L, FitClockTimerMath.remainingMillis(10_000L, 15_000L))
    }

    @Test
    fun countdownFormatRoundsUpAndSupportsHours() {
        assertEquals("00:01", FitClockTimerMath.formatDuration(1L))
        assertEquals("01:00", FitClockTimerMath.formatDuration(60_000L))
        assertEquals("00:00", FitClockTimerMath.formatDuration(0L))
        assertEquals("1:00:01", FitClockTimerMath.formatDuration(3_600_001L))
    }

    @Test
    fun widgetDesignerAcceptsOnlySupportedAccentColours() {
        assertEquals(
            FitClockWidgetDesignerOptions.ACCENT_BLUE,
            FitClockWidgetDesignerOptions.normalizeAccent(FitClockWidgetDesignerOptions.ACCENT_BLUE)
        )
        assertEquals(
            FitClockWidgetDesignerOptions.ACCENT_ORANGE,
            FitClockWidgetDesignerOptions.normalizeAccent(0xFF00AA55.toInt())
        )
    }

    @Test
    fun widgetDesignerNormalizesRadiusAndTypography() {
        assertEquals(14, FitClockWidgetDesignerOptions.normalizeRadiusDp(14))
        assertEquals(22, FitClockWidgetDesignerOptions.normalizeRadiusDp(21))
        assertEquals(30, FitClockWidgetDesignerOptions.normalizeRadiusDp(30))
        assertEquals(30, FitClockWidgetDesignerOptions.normalizeFontSizeSp(30))
        assertEquals(34, FitClockWidgetDesignerOptions.normalizeFontSizeSp(32))
        assertEquals(42, FitClockWidgetDesignerOptions.normalizeFontSizeSp(42))
    }
}
