package com.avinash.fitclock

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class FitClockLaunchTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun onboardingContinuesToClockHome() {
        composeRule.onNodeWithText("Welcome to your day").assertExists()
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText("FitClock").assertExists()
        composeRule.onNodeWithText("09:41").assertExists()
    }

    @Test
    fun bottomNavigationOpensHabits() {
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.onNodeWithText("Habits").performClick()
        composeRule.onNodeWithText("Your habits").assertExists()
        composeRule.onNodeWithText("Drink water").assertExists()
    }
}
