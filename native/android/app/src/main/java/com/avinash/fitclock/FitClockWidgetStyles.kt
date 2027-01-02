package com.avinash.fitclock

/**
 * Keeps the styles offered by the in-app gallery aligned with styles that the
 * native Android launcher provider can actually render.
 */
internal object FitClockWidgetStyles {
    fun fromPreviewLabel(label: String): String? = when (label) {
        "Digital" -> FitClockHomeWidgetProvider.STYLE_DIGITAL
        "Minimal" -> FitClockHomeWidgetProvider.STYLE_MINIMAL
        "Analog" -> FitClockHomeWidgetProvider.STYLE_ANALOG
        "Flip" -> FitClockHomeWidgetProvider.STYLE_FLIP
        "Roman" -> FitClockHomeWidgetProvider.STYLE_ROMAN
        "Steps" -> FitClockHomeWidgetProvider.STYLE_STEPS
        "Next alarm" -> FitClockHomeWidgetProvider.STYLE_NEXT_ALARM
        "Battery" -> FitClockHomeWidgetProvider.STYLE_BATTERY
        else -> null
    }
}
