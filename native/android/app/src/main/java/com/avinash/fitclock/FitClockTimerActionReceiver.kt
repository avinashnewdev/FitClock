package com.avinash.fitclock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Internal-only actions for timer controls and countdown completion. */
class FitClockTimerActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val widgetId = intent.getIntExtra(
            FitClockHomeWidgetProvider.EXTRA_WIDGET_ID,
            android.appwidget.AppWidgetManager.INVALID_APPWIDGET_ID
        )
        if (widgetId == android.appwidget.AppWidgetManager.INVALID_APPWIDGET_ID) return

        when (intent.action) {
            FitClockHomeWidgetProvider.ACTION_TIMER_TOGGLE ->
                FitClockHomeWidgetProvider.toggleTimer(context, widgetId)
            FitClockHomeWidgetProvider.ACTION_TIMER_RESET ->
                FitClockHomeWidgetProvider.resetTimer(context, widgetId)
            FitClockHomeWidgetProvider.ACTION_TIMER_FINISHED -> {
                val expectedEnd = intent.getLongExtra(
                    FitClockHomeWidgetProvider.EXTRA_TIMER_END,
                    0L
                )
                FitClockHomeWidgetProvider.onTimerFinished(context, widgetId, expectedEnd)
            }
        }
    }
}
