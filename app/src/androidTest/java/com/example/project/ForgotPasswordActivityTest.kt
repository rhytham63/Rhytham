package com.example.project.view

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.intent.Intents
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.project.view.auth.ForgotPasswordActivity
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ForgotPasswordActivityTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ForgotPasswordActivity>()

    @Before
    fun setUp() {
        Intents.init()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    // ── Field rendering ───────────────────────────────────────────────────────

    @Test
    fun forgotPassword_emailField_isDisplayed() {
        composeTestRule
            .onNodeWithTag("EmailField")
            .assertIsDisplayed()
    }

    @Test
    fun forgotPassword_submitButton_isDisplayed() {
        composeTestRule
            .onNodeWithTag("SubmitButton")
            .assertIsDisplayed()
    }

    // ── Input ─────────────────────────────────────────────────────────────────

    @Test
    fun forgotPassword_typingEmail_updatesField() {
        composeTestRule
            .onNodeWithTag("EmailField")
            .performTextInput("reset@gmail.com")

        composeTestRule
            .onNodeWithTag("EmailField")
            .assertTextContains("reset@gmail.com")
    }

    // ── Validation ────────────────────────────────────────────────────────────

    @Test
    fun forgotPassword_emptyEmail_doesNotSubmit() {
        composeTestRule
            .onNodeWithTag("SubmitButton")
            .performClick()

        composeTestRule.waitForIdle()

        // Still on screen — submit button still visible
        composeTestRule
            .onNodeWithTag("SubmitButton")
            .assertIsDisplayed()
    }

    @Test
    fun forgotPassword_validEmail_submitButtonEnabled() {
        composeTestRule
            .onNodeWithTag("EmailField")
            .performTextInput("valid@gmail.com")

        composeTestRule
            .onNodeWithTag("SubmitButton")
            .assertIsEnabled()
    }
}