package com.avinash.fitclock

/**
 * Keeps the in-app gallery aligned with styles supported by the native launcher provider.
 */
internal object FitClockWidgetStyles {
    fun fromPreviewLabel(label: String): String? = when (label) {
        "Digital" -> FitClockHomeWidgetProvider.STYLE_DIGITAL
        "Minimal" -> FitClockHomeWidgetProvider.STYLE_MINIMAL
        "Analog" -> FitClockHomeWidgetProvider.STYLE_ANALOG
        "Flip" -> FitClockHomeWidgetProvider.STYLE_FLIP
        "Roman" -> FitClockHomeWidgetProvider.STYLE_ROMAN
        "Timer" -> FitClockHomeWidgetProvider.STYLE_TIMER
        "Steps" -> FitClockHomeWidgetProvider.STYLE_STEPS
        "Next alarm" -> FitClockHomeWidgetProvider.STYLE_NEXT_ALARM
        "Battery" -> FitClockHomeWidgetProvider.STYLE_BATTERY
        else -> null
    }
}
