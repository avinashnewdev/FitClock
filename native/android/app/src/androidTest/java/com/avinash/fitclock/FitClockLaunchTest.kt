package com.avinash.fitclock

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import android.content.ComponentName
import android.content.pm.PackageManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FitClockLaunchTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun onboardingContinuesToClockHome() {
        composeRule.onNodeWithText("Welcome to your day").assertIsDisplayed()
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText("FitClock").assertIsDisplayed()
        composeRule.onNodeWithText("09:41").assertIsDisplayed()
    }

    @Test
    fun bottomNavigationOpensHabits() {
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithTag("nav-habits").performClick()
        composeRule.onNodeWithText("Your habits").assertIsDisplayed()
    }
    @Test
    fun widgetGalleryOffersLauncherWidget() {
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithTag("nav-widgets").performClick()
        composeRule.onNodeWithText("Real Android launcher widget").assertIsDisplayed()
        composeRule.onNodeWithText("Add to home screen").assertIsDisplayed()
    }
    @Test
    fun launcherWidgetProviderAndConfigurationActivityAreRegistered() {
        val context = composeRule.activity
        val receiver = context.packageManager.getReceiverInfo(
            ComponentName(context, FitClockHomeWidgetProvider::class.java),
            PackageManager.GET_META_DATA
        )
        assertTrue(receiver.enabled)
        assertTrue(receiver.exported)
        assertTrue(receiver.metaData?.containsKey("android.appwidget.provider") == true)

        val timerReceiver = context.packageManager.getReceiverInfo(
            ComponentName(context, FitClockTimerActionReceiver::class.java),
            0
        )
        assertTrue(timerReceiver.enabled)
        assertFalse(timerReceiver.exported)

        val configActivity = context.packageManager.getActivityInfo(
            ComponentName(context, FitClockWidgetConfigActivity::class.java),
            0
        )
        assertTrue(configActivity.enabled)
        assertTrue(configActivity.exported)
    }
}

