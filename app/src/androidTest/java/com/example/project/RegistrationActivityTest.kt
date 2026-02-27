package com.example.project.view

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.project.view.auth.LoginActivity
import com.example.project.view.auth.RegistrationActivity
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegistrationActivityTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<RegistrationActivity>()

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
    fun registerScreen_firstNameField_isDisplayed() {
        composeTestRule
            .onNodeWithTag("FirstNameField")
            .assertIsDisplayed()
    }

    @Test
    fun registerScreen_lastNameField_isDisplayed() {
        composeTestRule
            .onNodeWithTag("LastNameField")
            .assertIsDisplayed()
    }

    @Test
    fun registerScreen_emailField_isDisplayed() {
        composeTestRule
            .onNodeWithTag("EmailField")
            .assertIsDisplayed()
    }

    @Test
    fun registerScreen_passwordField_isDisplayed() {
        composeTestRule
            .onNodeWithTag("PasswordField")
            .assertIsDisplayed()
    }

    @Test
    fun registerScreen_signUpButton_isDisplayed() {
        composeTestRule
            .onNodeWithTag("SignUpButton")
            .assertIsDisplayed()
    }

    // ── Input ─────────────────────────────────────────────────────────────────

    @Test
    fun registerScreen_typingFirstName_updatesField() {
        composeTestRule
            .onNodeWithTag("FirstNameField")
            .performTextInput("John")

        composeTestRule
            .onNodeWithTag("FirstNameField")
            .assertTextContains("John")
    }

    @Test
    fun registerScreen_typingEmail_updatesField() {
        composeTestRule
            .onNodeWithTag("EmailField")
            .performTextInput("john@gmail.com")

        composeTestRule
            .onNodeWithTag("EmailField")
            .assertTextContains("john@gmail.com")
    }

    // ── Validation ────────────────────────────────────────────────────────────

    @Test
    fun registerScreen_emptyFields_doesNotNavigate() {
        composeTestRule
            .onNodeWithTag("SignUpButton")
            .performClick()

        composeTestRule.waitForIdle()

        // Still on registration screen
        composeTestRule
            .onNodeWithTag("SignUpButton")
            .assertIsDisplayed()
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    @Test
    fun goto_loginFromRegister() {
        composeTestRule
            .onNodeWithTag("SignIn")
            .performClick()

        composeTestRule.waitForIdle()
        intended(hasComponent(LoginActivity::class.java.name))
    }
}