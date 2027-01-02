package com.avinash.fitclock

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.os.SystemClock
import android.text.format.DateFormat
import android.view.View
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Launcher widgets rendered by Android RemoteViews, not in-app preview cards. */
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
        appWidgetIds.forEach { id -> cancelTimerCompletion(context, id) }
        preferences.edit().apply {
            appWidgetIds.forEach { id ->
                remove(styleKey(id))
                remove(darkKey(id))
                remove(timerDurationKey(id))
                remove(timerRemainingKey(id))
                remove(timerRunningKey(id))
                remove(timerEndKey(id))
                remove(timerFinishedKey(id))
                remove(accentKey(id))
                remove(radiusKey(id))
                remove(fontSizeKey(id))
                remove(showDateKey(id))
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
        const val STYLE_TIMER = "timer"
        const val STYLE_NEXT_ALARM = "next_alarm"
        const val STYLE_BATTERY = "battery"
        const val STYLE_STEPS = "steps"
        const val EXTRA_REQUESTED_STYLE = "com.avinash.fitclock.extra.REQUESTED_WIDGET_STYLE"
        const val EXTRA_WIDGET_ID = "com.avinash.fitclock.extra.WIDGET_ID"
        const val EXTRA_TIMER_END = "com.avinash.fitclock.extra.TIMER_END"
        const val ACTION_TIMER_TOGGLE = "com.avinash.fitclock.action.TIMER_TOGGLE"
        const val ACTION_TIMER_RESET = "com.avinash.fitclock.action.TIMER_RESET"
        const val ACTION_TIMER_FINISHED = "com.avinash.fitclock.action.TIMER_FINISHED"

        private const val PREFERENCES = "fitclock_home_widget_preferences"
        private const val DEFAULT_STYLE = STYLE_DIGITAL
        private const val DEFAULT_TIMER_DURATION_MS = 15 * 60 * 1000L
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
        private fun timerDurationKey(id: Int) = "timer_duration_$id"
        private fun timerRemainingKey(id: Int) = "timer_remaining_$id"
        private fun timerRunningKey(id: Int) = "timer_running_$id"
        private fun timerEndKey(id: Int) = "timer_end_$id"
        private fun timerFinishedKey(id: Int) = "timer_finished_$id"
        private fun accentKey(id: Int) = "accent_$id"
        private fun radiusKey(id: Int) = "radius_$id"
        private fun fontSizeKey(id: Int) = "font_size_$id"
        private fun showDateKey(id: Int) = "show_date_$id"

        const val DEFAULT_ACCENT = FitClockWidgetDesignerOptions.ACCENT_ORANGE
        const val DEFAULT_RADIUS_DP = 22
        const val DEFAULT_FONT_SIZE_SP = 34
        val CLOCK_DATE_STYLES = setOf(
            STYLE_DIGITAL, STYLE_MINIMAL, STYLE_ANALOG, STYLE_ROMAN, STYLE_FLIP
        )

        fun updateWidget(
            context: Context,
            appWidgetId: Int,
            style: String? = null,
            darkTheme: Boolean? = null,
            timerDurationMillis: Long? = null,
            accentColor: Int? = null,
            cornerRadiusDp: Int? = null,
            fontSizeSp: Int? = null,
            showDate: Boolean? = null
        ) {
            if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
            val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            val previousStyle = preferences.getString(styleKey(appWidgetId), DEFAULT_STYLE)
            if (timerDurationMillis != null) cancelTimerCompletion(context, appWidgetId)
            if (style != null && previousStyle == STYLE_TIMER && style != STYLE_TIMER) {
                resetTimerState(context, appWidgetId, preferences)
            }
            preferences.edit().apply {
                if (style != null) putString(styleKey(appWidgetId), style)
                if (darkTheme != null) putBoolean(darkKey(appWidgetId), darkTheme)
                if (timerDurationMillis != null) {
                    val safeDuration = FitClockTimerMath.clampDurationMillis(timerDurationMillis)
                    putLong(timerDurationKey(appWidgetId), safeDuration)
                    putLong(timerRemainingKey(appWidgetId), safeDuration)
                    putBoolean(timerRunningKey(appWidgetId), false)
                    putBoolean(timerFinishedKey(appWidgetId), false)
                    remove(timerEndKey(appWidgetId))
                }
                if (accentColor != null) putInt(accentKey(appWidgetId), FitClockWidgetDesignerOptions.normalizeAccent(accentColor))
                if (cornerRadiusDp != null) putInt(radiusKey(appWidgetId), FitClockWidgetDesignerOptions.normalizeRadiusDp(cornerRadiusDp))
                if (fontSizeSp != null) putInt(fontSizeKey(appWidgetId), FitClockWidgetDesignerOptions.normalizeFontSizeSp(fontSizeSp))
                if (showDate != null) putBoolean(showDateKey(appWidgetId), showDate)
            }.apply()

            val selectedStyle = preferences.getString(styleKey(appWidgetId), DEFAULT_STYLE)
                ?: DEFAULT_STYLE
            val isDark = preferences.getBoolean(darkKey(appWidgetId), false)
            AppWidgetManager.getInstance(context).updateAppWidget(
                appWidgetId,
                buildRemoteViews(context, appWidgetId, selectedStyle, isDark)
            )
        }

        /** Starts or pauses a widget-local countdown. */
        fun toggleTimer(context: Context, appWidgetId: Int) {
            if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
            val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            val duration = preferences.getLong(timerDurationKey(appWidgetId), DEFAULT_TIMER_DURATION_MS)
            val running = preferences.getBoolean(timerRunningKey(appWidgetId), false)

            if (running) {
                val endAt = preferences.getLong(timerEndKey(appWidgetId), 0L)
                val remaining = FitClockTimerMath.remainingMillis(endAt, System.currentTimeMillis())
                cancelTimerCompletion(context, appWidgetId)
                if (remaining == 0L) {
                    completeTimer(context, appWidgetId, endAt)
                } else {
                    preferences.edit()
                        .putBoolean(timerRunningKey(appWidgetId), false)
                        .putBoolean(timerFinishedKey(appWidgetId), false)
                        .putLong(timerRemainingKey(appWidgetId), remaining)
                        .remove(timerEndKey(appWidgetId))
                        .apply()
                }
            } else {
                val remaining = preferences.getLong(timerRemainingKey(appWidgetId), duration)
                    .takeIf { it > 0L } ?: duration
                val endAt = System.currentTimeMillis() + remaining
                preferences.edit()
                    .putBoolean(timerRunningKey(appWidgetId), true)
                    .putBoolean(timerFinishedKey(appWidgetId), false)
                    .putLong(timerRemainingKey(appWidgetId), remaining)
                    .putLong(timerEndKey(appWidgetId), endAt)
                    .apply()
                scheduleTimerCompletion(context, appWidgetId, endAt)
            }
            updateWidget(context, appWidgetId)
        }

        /** Resets a widget-local countdown to its configured duration. */
        fun resetTimer(context: Context, appWidgetId: Int) {
            if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
            val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            resetTimerState(context, appWidgetId, preferences)
            updateWidget(context, appWidgetId)
        }

        /** Called only by the app's explicit, non-exported timer receiver. */
        fun onTimerFinished(context: Context, appWidgetId: Int, expectedEnd: Long) {
            completeTimer(context, appWidgetId, expectedEnd)
            updateWidget(context, appWidgetId)
        }

        private fun resetTimerState(
            context: Context,
            appWidgetId: Int,
            preferences: android.content.SharedPreferences
        ) {
            cancelTimerCompletion(context, appWidgetId)
            val duration = preferences.getLong(timerDurationKey(appWidgetId), DEFAULT_TIMER_DURATION_MS)
            preferences.edit()
                .putBoolean(timerRunningKey(appWidgetId), false)
                .putBoolean(timerFinishedKey(appWidgetId), false)
                .putLong(timerRemainingKey(appWidgetId), duration)
                .remove(timerEndKey(appWidgetId))
                .apply()
        }

        private fun completeTimer(context: Context, appWidgetId: Int, expectedEnd: Long) {
            val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            val currentEnd = preferences.getLong(timerEndKey(appWidgetId), 0L)
            val isRunning = preferences.getBoolean(timerRunningKey(appWidgetId), false)
            if (!isRunning || currentEnd != expectedEnd || expectedEnd > System.currentTimeMillis()) return
            preferences.edit()
                .putBoolean(timerRunningKey(appWidgetId), false)
                .putBoolean(timerFinishedKey(appWidgetId), true)
                .putLong(timerRemainingKey(appWidgetId), 0L)
                .remove(timerEndKey(appWidgetId))
                .apply()
            cancelTimerCompletion(context, appWidgetId)
        }

        private fun timerCompletionPendingIntent(
            context: Context,
            appWidgetId: Int,
            expectedEnd: Long
        ): PendingIntent {
            val intent = Intent(context, FitClockTimerActionReceiver::class.java).apply {
                action = ACTION_TIMER_FINISHED
                putExtra(EXTRA_WIDGET_ID, appWidgetId)
                putExtra(EXTRA_TIMER_END, expectedEnd)
            }
            return PendingIntent.getBroadcast(
                context,
                appWidgetId * 10 + 3,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun scheduleTimerCompletion(context: Context, appWidgetId: Int, endAt: Long) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                endAt,
                timerCompletionPendingIntent(context, appWidgetId, endAt)
            )
        }

        private fun cancelTimerCompletion(context: Context, appWidgetId: Int) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pendingIntent = timerCompletionPendingIntent(context, appWidgetId, 0L)
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }

        private fun timerButtonBackground(accent: Int): Int = when (accent) {
            FitClockWidgetDesignerOptions.ACCENT_BLUE -> R.drawable.fitclock_timer_button_blue
            FitClockWidgetDesignerOptions.ACCENT_GREEN -> R.drawable.fitclock_timer_button_green
            FitClockWidgetDesignerOptions.ACCENT_VIOLET -> R.drawable.fitclock_timer_button_violet
            else -> R.drawable.fitclock_timer_button_orange
        }

        private fun widgetBackground(dark: Boolean, radiusDp: Int): Int = when (radiusDp) {
            in 0..17 -> if (dark) R.drawable.fitclock_widget_background_dark_small else R.drawable.fitclock_widget_background_small
            in 25..30 -> if (dark) R.drawable.fitclock_widget_background_dark_large else R.drawable.fitclock_widget_background_large
            else -> if (dark) R.drawable.fitclock_widget_background_dark else R.drawable.fitclock_widget_background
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
            val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            val accent = preferences.getInt(accentKey(appWidgetId), DEFAULT_ACCENT)
            val radius = preferences.getInt(radiusKey(appWidgetId), DEFAULT_RADIUS_DP)
            val fontSize = preferences.getInt(fontSizeKey(appWidgetId), DEFAULT_FONT_SIZE_SP)
            val showDate = preferences.getBoolean(showDateKey(appWidgetId), true)
            val background = widgetBackground(darkTheme, radius)

            views.setInt(R.id.widget_root, "setBackgroundResource", background)
            views.setTextViewTextSize(R.id.widget_time, android.util.TypedValue.COMPLEX_UNIT_SP, fontSize.toFloat())
            views.setTextViewTextSize(R.id.widget_flip_time, android.util.TypedValue.COMPLEX_UNIT_SP, (fontSize - 5).coerceAtLeast(24).toFloat())
            views.setTextViewTextSize(R.id.widget_timer_chronometer, android.util.TypedValue.COMPLEX_UNIT_SP, (fontSize - 2).toFloat())
            views.setTextViewTextSize(R.id.widget_value, android.util.TypedValue.COMPLEX_UNIT_SP, fontSize.toFloat())
            views.setTextColor(R.id.widget_timer_toggle, 0xFFFFFFFF.toInt())
            views.setInt(R.id.widget_timer_toggle, "setBackgroundResource", timerButtonBackground(accent))
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                val accentList = android.content.res.ColorStateList.valueOf(accent)
                listOf(
                    R.id.widget_analog_light, R.id.widget_analog_dark,
                    R.id.widget_roman_analog_light, R.id.widget_roman_analog_dark
                ).forEach { id ->
                    views.setColorStateList(id, "setDialTintList", accentList)
                }
            }
            listOf(
                R.id.widget_brand, R.id.widget_time, R.id.widget_flip_time,
                R.id.widget_value, R.id.widget_subtitle, R.id.widget_detail,
                R.id.widget_timer_chronometer,
                R.id.roman_12, R.id.roman_3, R.id.roman_6, R.id.roman_9
            ).forEach { id ->
                views.setTextColor(
                    id,
                    if (id == R.id.widget_subtitle || id == R.id.widget_detail) muted else ink
                )
            }
            views.setViewVisibility(R.id.widget_time, View.GONE)
            views.setViewVisibility(R.id.widget_flip_time, View.GONE)
            views.setViewVisibility(R.id.widget_value, View.GONE)
            views.setViewVisibility(R.id.widget_timer_chronometer, View.GONE)
            views.setViewVisibility(R.id.widget_timer_controls, View.GONE)
            views.setViewVisibility(R.id.widget_analog_holder, View.GONE)
            views.setViewVisibility(R.id.widget_roman, View.GONE)
            views.setViewVisibility(R.id.widget_brand, View.VISIBLE)
            views.setViewVisibility(R.id.widget_subtitle, View.VISIBLE)
            views.setViewVisibility(R.id.widget_detail, View.VISIBLE)
            views.setInt(
                R.id.widget_flip_time,
                "setBackgroundResource",
                if (darkTheme) R.drawable.fitclock_widget_flip_panel_dark
                else R.drawable.fitclock_widget_flip_panel
            )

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
                STYLE_TIMER -> renderTimer(context, views, appWidgetId)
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
                        views.setTextViewText(R.id.widget_subtitle, "Next system alarm")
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

            if (!showDate && style in CLOCK_DATE_STYLES) {
                views.setViewVisibility(R.id.widget_subtitle, View.GONE)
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

        private fun renderTimer(
            context: Context,
            views: RemoteViews,
            appWidgetId: Int
        ) {
            val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            val duration = preferences.getLong(timerDurationKey(appWidgetId), DEFAULT_TIMER_DURATION_MS)
            var running = preferences.getBoolean(timerRunningKey(appWidgetId), false)
            var finished = preferences.getBoolean(timerFinishedKey(appWidgetId), false)
            var remaining = if (running) {
                val endAt = preferences.getLong(timerEndKey(appWidgetId), 0L)
                FitClockTimerMath.remainingMillis(endAt, System.currentTimeMillis())
            } else {
                preferences.getLong(timerRemainingKey(appWidgetId), duration)
            }

            if (running && remaining <= 0L) {
                val endAt = preferences.getLong(timerEndKey(appWidgetId), 0L)
                completeTimer(context, appWidgetId, endAt)
                running = false
                finished = true
                remaining = 0L
            }

            views.setTextViewText(R.id.widget_brand, "FITCLOCK TIMER")
            views.setViewVisibility(R.id.widget_timer_controls, View.VISIBLE)
            views.setTextViewText(
                R.id.widget_subtitle,
                when {
                    running -> "COUNTING DOWN"
                    finished -> "COMPLETE"
                    remaining < duration -> "PAUSED"
                    else -> "READY"
                }
            )
            views.setTextViewText(R.id.widget_detail, "Completion refresh may be delayed in power saver")
            views.setTextViewText(R.id.widget_timer_toggle, if (running) "Pause" else if (finished) "Restart" else "Start")
            views.setTextViewText(R.id.widget_timer_reset, "Reset")

            if (running) {
                views.setViewVisibility(R.id.widget_timer_chronometer, View.VISIBLE)
                views.setViewVisibility(R.id.widget_value, View.GONE)
                val elapsedBase = SystemClock.elapsedRealtime() + remaining
                views.setChronometerCountDown(R.id.widget_timer_chronometer, true)
                views.setChronometer(R.id.widget_timer_chronometer, elapsedBase, "%s", true)
                scheduleTimerCompletion(
                    context,
                    appWidgetId,
                    preferences.getLong(timerEndKey(appWidgetId), System.currentTimeMillis() + remaining)
                )
            } else {
                views.setViewVisibility(R.id.widget_timer_chronometer, View.GONE)
                views.setViewVisibility(R.id.widget_value, View.VISIBLE)
                views.setTextViewText(R.id.widget_value, formatDuration(remaining))
            }

            val toggleIntent = Intent(context, FitClockTimerActionReceiver::class.java).apply {
                action = ACTION_TIMER_TOGGLE
                putExtra(EXTRA_WIDGET_ID, appWidgetId)
            }
            val resetIntent = Intent(context, FitClockTimerActionReceiver::class.java).apply {
                action = ACTION_TIMER_RESET
                putExtra(EXTRA_WIDGET_ID, appWidgetId)
            }
            val togglePendingIntent = PendingIntent.getBroadcast(
                context, appWidgetId * 10 + 1, toggleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val resetPendingIntent = PendingIntent.getBroadcast(
                context, appWidgetId * 10 + 2, resetIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_timer_toggle, togglePendingIntent)
            views.setOnClickPendingIntent(R.id.widget_timer_reset, resetPendingIntent)
        }

        private fun formatDuration(milliseconds: Long): String =
            FitClockTimerMath.formatDuration(milliseconds)

        private fun dateLabel(): String =
            SimpleDateFormat("EEE · d MMM", Locale.getDefault()).format(Date())
    }
}
