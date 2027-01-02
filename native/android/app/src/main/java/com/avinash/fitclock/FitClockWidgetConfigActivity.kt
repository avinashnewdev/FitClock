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
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView

/** Per-widget style, duration and light/dark configuration screen. */
class FitClockWidgetConfigActivity : Activity() {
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
            text = "Choose a home-screen style and appearance."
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
        durationPanel.addView(TextView(this).apply {
            text = "COUNTDOWN LENGTH · MINUTES"
            textSize = 10f
            letterSpacing = 0.12f
            setTextColor(Color.rgb(125, 122, 113))
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
            setPadding(0, dp(14), 0, dp(4))
        }, matchWidthWrap())
        val durationPicker = NumberPicker(this).apply {
            minValue = 1
            maxValue = 180
            value = 15
            wrapSelectorWheel = false
            contentDescription = "Countdown duration in minutes"
        }
        durationPanel.addView(durationPicker, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            dp(116)
        ))
        root.addView(durationPanel, matchWidthWrap())
        styleGroup.setOnCheckedChangeListener { group, checkedId ->
            val selected = group.findViewById<RadioButton>(checkedId)?.tag as? String
            durationPanel.visibility = if (selected == FitClockHomeWidgetProvider.STYLE_TIMER) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }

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
            isChecked = true
        })
        themeGroup.addView(RadioButton(this).apply {
            id = darkId
            text = "Graphite"
            textSize = 14f
            setTextColor(Color.rgb(30, 30, 30))
            buttonTintList = ColorStateList.valueOf(Color.rgb(242, 96, 31))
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
                FitClockHomeWidgetProvider.updateWidget(
                    context = this@FitClockWidgetConfigActivity,
                    appWidgetId = appWidgetId,
                    style = selected,
                    darkTheme = themeGroup.checkedRadioButtonId == darkId,
                    timerDurationMillis = if (selected == FitClockHomeWidgetProvider.STYLE_TIMER) {
                        durationPicker.value * 60_000L
                    } else {
                        null
                    }
                )
                setResult(
                    RESULT_OK,
                    Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                )
                finish()
            }
        }, matchWidthWrap().apply { topMargin = dp(22) })

        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            addView(root)
        }
        setContentView(scrollView)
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
