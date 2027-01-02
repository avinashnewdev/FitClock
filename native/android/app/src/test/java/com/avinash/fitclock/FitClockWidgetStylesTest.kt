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
        assertEquals(FitClockHomeWidgetProvider.STYLE_STEPS, FitClockWidgetStyles.fromPreviewLabel("Steps"))
        assertEquals(FitClockHomeWidgetProvider.STYLE_NEXT_ALARM, FitClockWidgetStyles.fromPreviewLabel("Next alarm"))
        assertEquals(FitClockHomeWidgetProvider.STYLE_BATTERY, FitClockWidgetStyles.fromPreviewLabel("Battery"))
    }

    @Test
    fun doesNotOfferPreviewOnlyTimerAsLauncherWidget() {
        assertNull(FitClockWidgetStyles.fromPreviewLabel("Timer"))
    }

    @Test
    fun unknownPreviewIsNotSilentlyConvertedToDigital() {
        assertNull(FitClockWidgetStyles.fromPreviewLabel("Unknown"))
    }
}
