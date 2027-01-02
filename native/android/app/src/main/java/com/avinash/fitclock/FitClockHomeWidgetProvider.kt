package com.avinash.fitclock

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.text.format.DateFormat
import android.view.View
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Launcher widgets rendered by Android RemoteViews, not an in-app preview. */
class FitClockHomeWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateWidget(context, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action in REFRESH_ACTIONS) refreshAll(context)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        preferences.edit().apply {
            appWidgetIds.forEach { id ->
                remove(styleKey(id))
                remove(darkKey(id))
            }
        }.apply()
        super.onDeleted(context, appWidgetIds)
    }

    companion object {
        const val STYLE_DIGITAL = "digital"
        const val STYLE_MINIMAL = "minimal"
        const val STYLE_ANALOG = "analog"
        const val STYLE_ROMAN = "roman"
        const val STYLE_FLIP = "flip"
        const val STYLE_NEXT_ALARM = "next_alarm"
        const val STYLE_BATTERY = "battery"
        const val STYLE_STEPS = "steps"
        const val EXTRA_REQUESTED_STYLE = "com.avinash.fitclock.extra.REQUESTED_WIDGET_STYLE"

        private const val PREFERENCES = "fitclock_home_widget_preferences"
        private const val DEFAULT_STYLE = STYLE_DIGITAL
        private const val ACTION_OPEN_APP = "com.avinash.fitclock.OPEN_FROM_WIDGET"

        private val REFRESH_ACTIONS = setOf(
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED
        )

        private fun styleKey(id: Int) = "style_$id"
        private fun darkKey(id: Int) = "dark_$id"

        fun updateWidget(
            context: Context,
            appWidgetId: Int,
            style: String? = null,
            darkTheme: Boolean? = null
        ) {
            if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
            val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            preferences.edit().apply {
                if (style != null) putString(styleKey(appWidgetId), style)
                if (darkTheme != null) putBoolean(darkKey(appWidgetId), darkTheme)
            }.apply()

            val selectedStyle = preferences.getString(styleKey(appWidgetId), DEFAULT_STYLE)
                ?: DEFAULT_STYLE
            val isDark = preferences.getBoolean(darkKey(appWidgetId), false)
            AppWidgetManager.getInstance(context).updateAppWidget(
                appWidgetId,
                buildRemoteViews(context, appWidgetId, selectedStyle, isDark)
            )
        }

        private fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val provider = ComponentName(context, FitClockHomeWidgetProvider::class.java)
            manager.getAppWidgetIds(provider).forEach { updateWidget(context, it) }
        }

        private fun buildRemoteViews(
            context: Context,
            appWidgetId: Int,
            style: String,
            darkTheme: Boolean
        ): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.fitclock_home_widget)
            val ink = if (darkTheme) 0xFFF3F2EE.toInt() else 0xFF151515.toInt()
            val muted = if (darkTheme) 0xFFB0AEA6.toInt() else 0xFF77756E.toInt()
            val background = if (darkTheme) {
                R.drawable.fitclock_widget_background_dark
            } else {
                R.drawable.fitclock_widget_background
            }

            views.setInt(R.id.widget_root, "setBackgroundResource", background)
            listOf(
                R.id.widget_brand, R.id.widget_time, R.id.widget_flip_time,
                R.id.widget_value, R.id.widget_subtitle, R.id.widget_detail,
                R.id.roman_12, R.id.roman_3, R.id.roman_6, R.id.roman_9
            ).forEach { id ->
                runCatching { views.setTextColor(id, if (id == R.id.widget_subtitle || id == R.id.widget_detail) muted else ink) }
            }
            views.setViewVisibility(R.id.widget_time, View.GONE)
            views.setViewVisibility(R.id.widget_flip_time, View.GONE)
            views.setInt(
                R.id.widget_flip_time,
                "setBackgroundResource",
                if (darkTheme) R.drawable.fitclock_widget_flip_panel_dark
                else R.drawable.fitclock_widget_flip_panel
            )
            views.setViewVisibility(R.id.widget_value, View.GONE)
            views.setViewVisibility(R.id.widget_analog_holder, View.GONE)
            views.setViewVisibility(R.id.widget_roman, View.GONE)
            views.setViewVisibility(R.id.widget_brand, View.VISIBLE)
            views.setViewVisibility(R.id.widget_subtitle, View.VISIBLE)
            views.setViewVisibility(R.id.widget_detail, View.VISIBLE)

            when (style) {
                STYLE_MINIMAL -> {
                    views.setViewVisibility(R.id.widget_brand, View.GONE)
                    views.setViewVisibility(R.id.widget_detail, View.GONE)
                    views.setViewVisibility(R.id.widget_time, View.VISIBLE)
                    views.setTextViewText(R.id.widget_subtitle, dateLabel())
                }
                STYLE_ANALOG -> {
                    views.setViewVisibility(R.id.widget_brand, View.GONE)
                    views.setViewVisibility(R.id.widget_analog_holder, View.VISIBLE)
                    views.setViewVisibility(R.id.widget_analog_light, if (darkTheme) View.GONE else View.VISIBLE)
                    views.setViewVisibility(R.id.widget_analog_dark, if (darkTheme) View.VISIBLE else View.GONE)
                    views.setTextViewText(R.id.widget_subtitle, dateLabel())
                    views.setTextViewText(R.id.widget_detail, "FITCLOCK")
                }
                STYLE_ROMAN -> {
                    views.setViewVisibility(R.id.widget_brand, View.GONE)
                    views.setViewVisibility(R.id.widget_roman, View.VISIBLE)
                    views.setViewVisibility(R.id.widget_roman_analog_light, if (darkTheme) View.GONE else View.VISIBLE)
                    views.setViewVisibility(R.id.widget_roman_analog_dark, if (darkTheme) View.VISIBLE else View.GONE)
                    views.setTextColor(R.id.roman_12, ink)
                    views.setTextColor(R.id.roman_3, ink)
                    views.setTextColor(R.id.roman_6, ink)
                    views.setTextColor(R.id.roman_9, ink)
                    views.setTextViewText(R.id.widget_subtitle, dateLabel())
                    views.setTextViewText(R.id.widget_detail, "ROMAN ANALOG")
                }
                STYLE_FLIP -> {
                    views.setTextViewText(R.id.widget_brand, "FLIP DIGITAL")
                    views.setViewVisibility(R.id.widget_flip_time, View.VISIBLE)
                    views.setTextViewText(R.id.widget_subtitle, dateLabel())
                    views.setTextViewText(R.id.widget_detail, "LIVE CLOCK DISPLAY")
                }
                STYLE_NEXT_ALARM -> {
                    views.setTextViewText(R.id.widget_brand, "NEXT ALARM")
                    views.setViewVisibility(R.id.widget_value, View.VISIBLE)
                    val nextAlarm = runCatching {
                        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).nextAlarmClock
                    }.getOrNull()
                    if (nextAlarm == null) {
                        views.setTextViewText(R.id.widget_value, "—")
                        views.setTextViewText(R.id.widget_subtitle, "No upcoming alarm")
                        views.setTextViewText(R.id.widget_detail, "Set an alarm in FitClock")
                    } else {
                        val pattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a"
                        val time = SimpleDateFormat(pattern, Locale.getDefault())
                            .format(Date(nextAlarm.triggerTime))
                        val date = SimpleDateFormat("EEE, d MMM", Locale.getDefault())
                            .format(Date(nextAlarm.triggerTime))
                        views.setTextViewText(R.id.widget_value, time)
                        views.setTextViewText(R.id.widget_subtitle, "Next scheduled alarm")
                        views.setTextViewText(R.id.widget_detail, date)
                    }
                }
                STYLE_BATTERY -> {
                    views.setTextViewText(R.id.widget_brand, "DEVICE BATTERY")
                    views.setViewVisibility(R.id.widget_value, View.VISIBLE)
                    val battery = runCatching {
                        val manager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
                        manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
                    }.getOrDefault(-1)
                    views.setTextViewText(R.id.widget_value, if (battery in 0..100) "$battery%" else "—")
                    views.setTextViewText(R.id.widget_subtitle, "Current battery level")
                    views.setTextViewText(R.id.widget_detail, "Refreshes periodically")
                }
                STYLE_STEPS -> {
                    views.setTextViewText(R.id.widget_brand, "DAILY STEPS")
                    views.setViewVisibility(R.id.widget_value, View.VISIBLE)
                    views.setTextViewText(R.id.widget_value, "Not connected")
                    views.setTextViewText(R.id.widget_subtitle, "Step tracking is not enabled")
                    views.setTextViewText(R.id.widget_detail, "Open FitClock to set it up")
                }
                else -> {
                    views.setTextViewText(R.id.widget_brand, "FITCLOCK")
                    views.setViewVisibility(R.id.widget_time, View.VISIBLE)
                    views.setTextViewText(R.id.widget_subtitle, dateLabel())
                    views.setTextViewText(R.id.widget_detail, "CLOCK · FITNESS · HABITS")
                }
            }

            val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                ?: Intent(context, MainActivity::class.java)
            launchIntent.action = ACTION_OPEN_APP
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            val clickIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, clickIntent)
            return views
        }

        private fun dateLabel(): String =
            SimpleDateFormat("EEE · d MMM", Locale.getDefault()).format(Date())
    }
}
