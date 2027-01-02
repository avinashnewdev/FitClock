package com.avinash.fitclock

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView

/** Per-widget style, timer, typography, accent and card-surface configuration. */
class FitClockWidgetConfigActivity : Activity() {
    private data class AccentOption(val label: String, val color: Int)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        setResult(RESULT_CANCELED)
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val requestedStyle = intent.getStringExtra(
            FitClockHomeWidgetProvider.EXTRA_REQUESTED_STYLE
        ) ?: FitClockHomeWidgetProvider.STYLE_DIGITAL
        val preferences = getSharedPreferences("fitclock_home_widget_preferences", MODE_PRIVATE)
        val savedDuration = (preferences.getLong("timer_duration_$appWidgetId", 900_000L) / 60_000L)
            .toInt().coerceIn(1, 180)
        val savedAccent = preferences.getInt("accent_$appWidgetId", FitClockHomeWidgetProvider.DEFAULT_ACCENT)
        val savedRadius = preferences.getInt("radius_$appWidgetId", FitClockHomeWidgetProvider.DEFAULT_RADIUS_DP)
        val savedFontSize = preferences.getInt("font_size_$appWidgetId", FitClockHomeWidgetProvider.DEFAULT_FONT_SIZE_SP)
        val savedShowDate = preferences.getBoolean("show_date_$appWidgetId", true)
        val savedDarkTheme = preferences.getBoolean("dark_$appWidgetId", false)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(28), dp(24), dp(24))
            setBackgroundColor(Color.rgb(236, 235, 231))
        }
        root.addView(TextView(this).apply {
            text = "FitClock widget"
            textSize = 25f
            setTextColor(Color.rgb(21, 21, 21))
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        }, matchWidthWrap())
        root.addView(TextView(this).apply {
            text = "Configure the appearance of this home-screen widget."
            textSize = 14f
            setTextColor(Color.rgb(110, 108, 101))
            setPadding(0, dp(6), 0, dp(16))
        }, matchWidthWrap())

        addSectionTitle(root, "WIDGET STYLE")
        val styleGroup = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        val styles = listOf(
            "Digital clock" to FitClockHomeWidgetProvider.STYLE_DIGITAL,
            "Minimal clock" to FitClockHomeWidgetProvider.STYLE_MINIMAL,
            "Analog clock" to FitClockHomeWidgetProvider.STYLE_ANALOG,
            "Roman analog" to FitClockHomeWidgetProvider.STYLE_ROMAN,
            "Flip-style digital" to FitClockHomeWidgetProvider.STYLE_FLIP,
            "Timer countdown" to FitClockHomeWidgetProvider.STYLE_TIMER,
            "Next alarm" to FitClockHomeWidgetProvider.STYLE_NEXT_ALARM,
            "Battery" to FitClockHomeWidgetProvider.STYLE_BATTERY,
            "Steps · setup required" to FitClockHomeWidgetProvider.STYLE_STEPS
        )
        styles.forEach { item ->
            styleGroup.addView(RadioButton(this).apply {
                id = View.generateViewId()
                tag = item.second
                text = item.first
                textSize = 15f
                setTextColor(Color.rgb(30, 30, 30))
                buttonTintList = ColorStateList.valueOf(Color.rgb(242, 96, 31))
                setPadding(0, dp(4), 0, dp(4))
                isChecked = item.second == requestedStyle
            })
        }
        root.addView(styleGroup, matchWidthWrap())

        val durationPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = if (requestedStyle == FitClockHomeWidgetProvider.STYLE_TIMER) View.VISIBLE else View.GONE
        }
        addSectionTitle(durationPanel, "COUNTDOWN LENGTH · MINUTES")
        val durationPicker = NumberPicker(this).apply {
            minValue = 1
            maxValue = 180
            value = savedDuration
            wrapSelectorWheel = false
            contentDescription = "Countdown duration in minutes"
        }
        durationPanel.addView(durationPicker, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, dp(116)
        ))
        root.addView(durationPanel, matchWidthWrap())
        styleGroup.setOnCheckedChangeListener { group, checkedId ->
            val selected = group.findViewById<RadioButton>(checkedId)?.tag as? String
            durationPanel.visibility = if (selected == FitClockHomeWidgetProvider.STYLE_TIMER) View.VISIBLE else View.GONE
        }

        addSectionTitle(root, "ACCENT COLOUR")
        val accentOptions = listOf(
            AccentOption("FitClock Orange", FitClockWidgetDesignerOptions.ACCENT_ORANGE),
            AccentOption("Ocean Blue", FitClockWidgetDesignerOptions.ACCENT_BLUE),
            AccentOption("Forest Green", FitClockWidgetDesignerOptions.ACCENT_GREEN),
            AccentOption("Violet", FitClockWidgetDesignerOptions.ACCENT_VIOLET)
        )
        val accentGroup = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        accentOptions.forEach { option ->
            accentGroup.addView(RadioButton(this).apply {
                id = View.generateViewId()
                tag = option.color
                text = option.label
                textSize = 14f
                setTextColor(Color.rgb(30, 30, 30))
                buttonTintList = ColorStateList.valueOf(option.color)
                isChecked = option.color == savedAccent
            })
        }
        root.addView(accentGroup, matchWidthWrap())

        addSectionTitle(root, "CARD CORNER RADIUS")
        val radiusGroup = RadioGroup(this).apply { orientation = RadioGroup.HORIZONTAL }
        listOf(14 to "Soft", 22 to "Classic", 30 to "Round").forEach { (radius, label) ->
            radiusGroup.addView(RadioButton(this).apply {
                id = View.generateViewId()
                tag = radius
                text = label
                textSize = 13f
                setTextColor(Color.rgb(30, 30, 30))
                buttonTintList = ColorStateList.valueOf(Color.rgb(242, 96, 31))
                isChecked = radius == savedRadius
            })
        }
        root.addView(radiusGroup, matchWidthWrap())

        addSectionTitle(root, "CLOCK TYPE SIZE")
        val fontGroup = RadioGroup(this).apply { orientation = RadioGroup.HORIZONTAL }
        listOf(30 to "Small", 34 to "Medium", 42 to "Large").forEach { (size, label) ->
            fontGroup.addView(RadioButton(this).apply {
                id = View.generateViewId()
                tag = size
                text = label
                textSize = 13f
                setTextColor(Color.rgb(30, 30, 30))
                buttonTintList = ColorStateList.valueOf(Color.rgb(242, 96, 31))
                isChecked = size == savedFontSize
            })
        }
        root.addView(fontGroup, matchWidthWrap())

        val showDate = CheckBox(this).apply {
            text = "Show date on clock widgets"
            textSize = 14f
            setTextColor(Color.rgb(30, 30, 30))
            buttonTintList = ColorStateList.valueOf(Color.rgb(242, 96, 31))
            isChecked = savedShowDate
            setPadding(0, dp(12), 0, dp(4))
        }
        root.addView(showDate, matchWidthWrap())

        addSectionTitle(root, "WIDGET APPEARANCE")
        val themeGroup = RadioGroup(this).apply { orientation = RadioGroup.HORIZONTAL }
        val lightId = View.generateViewId()
        val darkId = View.generateViewId()
        themeGroup.addView(RadioButton(this).apply {
            id = lightId
            text = "Warm light"
            textSize = 14f
            setTextColor(Color.rgb(30, 30, 30))
            buttonTintList = ColorStateList.valueOf(Color.rgb(242, 96, 31))
            isChecked = !savedDarkTheme
        })
        themeGroup.addView(RadioButton(this).apply {
            id = darkId
            text = "Graphite"
            textSize = 14f
            setTextColor(Color.rgb(30, 30, 30))
            buttonTintList = ColorStateList.valueOf(Color.rgb(242, 96, 31))
            isChecked = savedDarkTheme
        })
        root.addView(themeGroup, matchWidthWrap())

        root.addView(Button(this).apply {
            text = "Save widget"
            textSize = 14f
            setTextColor(Color.WHITE)
            backgroundTintList = ColorStateList.valueOf(Color.rgb(242, 96, 31))
            isAllCaps = false
            setOnClickListener {
                val selected = styleGroup.findViewById<RadioButton>(styleGroup.checkedRadioButtonId)
                    ?.tag as? String ?: requestedStyle
                val accent = (accentGroup.findViewById<RadioButton>(accentGroup.checkedRadioButtonId)
                    ?.tag as? Int) ?: FitClockHomeWidgetProvider.DEFAULT_ACCENT
                val radius = (radiusGroup.findViewById<RadioButton>(radiusGroup.checkedRadioButtonId)
                    ?.tag as? Int) ?: FitClockWidgetDesignerOptions.normalizeRadiusDp(22)
                val fontSize = (fontGroup.findViewById<RadioButton>(fontGroup.checkedRadioButtonId)
                    ?.tag as? Int) ?: FitClockWidgetDesignerOptions.normalizeFontSizeSp(34)
                FitClockHomeWidgetProvider.updateWidget(
                    context = this@FitClockWidgetConfigActivity,
                    appWidgetId = appWidgetId,
                    style = selected,
                    darkTheme = themeGroup.checkedRadioButtonId == darkId,
                    timerDurationMillis = if (selected == FitClockHomeWidgetProvider.STYLE_TIMER) {
                        durationPicker.value * 60_000L
                    } else null,
                    accentColor = accent,
                    cornerRadiusDp = radius,
                    fontSizeSp = fontSize,
                    showDate = showDate.isChecked
                )
                setResult(
                    RESULT_OK,
                    Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                )
                finish()
            }
        }, matchWidthWrap().apply { topMargin = dp(22) })

        setContentView(ScrollView(this).apply {
            isFillViewport = true
            addView(root)
        })
    }

    private fun addSectionTitle(parent: LinearLayout, title: String) {
        parent.addView(TextView(this).apply {
            text = title
            textSize = 10f
            letterSpacing = 0.12f
            setTextColor(Color.rgb(125, 122, 113))
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
            setPadding(0, dp(18), 0, dp(6))
        }, matchWidthWrap())
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun matchWidthWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    )
}
