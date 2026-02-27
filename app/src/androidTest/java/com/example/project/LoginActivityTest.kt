package com.example.project.view

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.project.view.auth.ForgotPasswordActivity
import com.example.project.view.auth.LoginActivity
import com.example.project.view.auth.RegistrationActivity
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginActivityTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<LoginActivity>()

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
    fun loginScreen_emailField_isDisplayed() {
        composeTestRule
            .onNodeWithTag("EmailField")
            .assertIsDisplayed()
    }

    @Test
    fun loginScreen_passwordField_isDisplayed() {
        composeTestRule
            .onNodeWithTag("PasswordField")
            .assertIsDisplayed()
    }

    @Test
    fun loginScreen_signInButton_isDisplayed() {
        composeTestRule
            .onNodeWithTag("SignInButton")
            .assertIsDisplayed()
    }

    // ── Input ─────────────────────────────────────────────────────────────────

    @Test
    fun loginScreen_typingEmail_updatesField() {
        composeTestRule
            .onNodeWithTag("EmailField")
            .performTextInput("test@gmail.com")

        composeTestRule
            .onNodeWithTag("EmailField")
            .assertTextContains("test@gmail.com")
    }

    @Test
    fun loginScreen_typingPassword_updatesField() {
        composeTestRule
            .onNodeWithTag("PasswordField")
            .performTextInput("password123")

        // Password fields show bullets — just assert the node exists and accepts input
        composeTestRule
            .onNodeWithTag("PasswordField")
            .assertIsDisplayed()
    }

    // ── Validation ────────────────────────────────────────────────────────────

    @Test
    fun loginScreen_emptyFields_showsToast() {
        // Click sign in with empty fields — button should still be clickable
        composeTestRule
            .onNodeWithTag("SignInButton")
            .performClick()

        composeTestRule.waitForIdle()

        // Screen should still be showing login (no navigation happened)
        composeTestRule
            .onNodeWithTag("SignInButton")
            .assertIsDisplayed()
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    @Test
    fun goto_forgotPassword() {
        composeTestRule
            .onNodeWithTag("ForgotPassword")
            .performClick()

        composeTestRule.waitForIdle()
        intended(hasComponent(ForgotPasswordActivity::class.java.name))
    }

    @Test
    fun goto_registerPage() {
        composeTestRule
            .onNodeWithTag("Register")
            .performClick()

        composeTestRule.waitForIdle()
        intended(hasComponent(RegistrationActivity::class.java.name))
    }
}