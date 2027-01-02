package com.avinash.fitclock

/** Validated appearance choices shared by the widget editor and RemoteViews renderer. */
internal object FitClockWidgetDesignerOptions {
    const val ACCENT_ORANGE = 0xFFF2601F.toInt()
    const val ACCENT_BLUE = 0xFF3D73CD.toInt()
    const val ACCENT_GREEN = 0xFF228B68.toInt()
    const val ACCENT_VIOLET = 0xFF8458B8.toInt()

    private val accents = setOf(ACCENT_ORANGE, ACCENT_BLUE, ACCENT_GREEN, ACCENT_VIOLET)

    fun normalizeAccent(color: Int): Int =
        if (color in accents) color else ACCENT_ORANGE

    fun normalizeRadiusDp(radius: Int): Int =
        if (radius in setOf(14, 22, 30)) radius else 22

    fun normalizeFontSizeSp(size: Int): Int =
        if (size in setOf(30, 34, 42)) size else 34
}
