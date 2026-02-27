package com.example.project

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.project.model.UserModel
import com.example.project.repo.UserRepo
import com.example.project.viewmodel.UserViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.*

class UserViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    // ── login ─────────────────────────────────────────────────────────────────

    @Test
    fun login_success_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(true, "Login success")
            null
        }.`when`(repo).login(eq("test@gmail.com"), eq("password123"), any())

        var successResult = false
        var messageResult = ""

        viewModel.login("test@gmail.com", "password123") { success, message ->
            successResult = success
            messageResult = message
        }

        assertTrue(successResult)
        assertEquals("Login success", messageResult)
        verify(repo).login(eq("test@gmail.com"), eq("password123"), any())
    }

    @Test
    fun login_failure_wrongPassword_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(false, "The password is invalid")
            null
        }.`when`(repo).login(eq("test@gmail.com"), eq("wrongpass"), any())

        var successResult = true
        var messageResult = ""

        viewModel.login("test@gmail.com", "wrongpass") { success, message ->
            successResult = success
            messageResult = message
        }

        assertFalse(successResult)
        assertEquals("The password is invalid", messageResult)
    }

    @Test
    fun login_failure_userNotFound_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(false, "There is no user record corresponding to this email")
            null
        }.`when`(repo).login(eq("unknown@gmail.com"), eq("pass123"), any())

        var successResult = true

        viewModel.login("unknown@gmail.com", "pass123") { success, _ ->
            successResult = success
        }

        assertFalse(successResult)
    }

    // ── register ──────────────────────────────────────────────────────────────

    @Test
    fun register_success_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, String) -> Unit>(2)
            callback(true, "Registration success", "user_123")
            null
        }.`when`(repo).register(eq("new@gmail.com"), eq("password"), any())

        var successResult = false
        var uidResult = ""

        viewModel.register("new@gmail.com", "password") { success, _, uid ->
            successResult = success
            uidResult = uid
        }

        assertTrue(successResult)
        assertEquals("user_123", uidResult)
        verify(repo).register(eq("new@gmail.com"), eq("password"), any())
    }

    @Test
    fun register_failure_emailAlreadyUsed_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, String) -> Unit>(2)
            callback(false, "The email address is already in use", "")
            null
        }.`when`(repo).register(eq("existing@gmail.com"), eq("pass123"), any())

        var successResult = true
        var uidResult = "something"

        viewModel.register("existing@gmail.com", "pass123") { success, _, uid ->
            successResult = success
            uidResult = uid
        }

        assertFalse(successResult)
        assertEquals("", uidResult)
    }

    // ── forgetPassword ────────────────────────────────────────────────────────

    @Test
    fun forgetPassword_success_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Reset email sent to test@gmail.com")
            null
        }.`when`(repo).forgetPassword(eq("test@gmail.com"), any())

        var successResult = false
        var messageResult = ""

        viewModel.forgetPassword("test@gmail.com") { success, message ->
            successResult = success
            messageResult = message
        }

        assertTrue(successResult)
        assertEquals("Reset email sent to test@gmail.com", messageResult)
        verify(repo).forgetPassword(eq("test@gmail.com"), any())
    }

    @Test
    fun forgetPassword_failure_invalidEmail_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(false, "There is no user record corresponding to this email")
            null
        }.`when`(repo).forgetPassword(eq("noone@gmail.com"), any())

        var successResult = true

        viewModel.forgetPassword("noone@gmail.com") { success, _ ->
            successResult = success
        }

        assertFalse(successResult)
    }

    // ── addUserToDatabase ─────────────────────────────────────────────────────

    @Test
    fun addUserToDatabase_success_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        val user = UserModel(
            id        = "user_123",
            firstName = "John",
            lastName  = "Doe",
            gender    = "Male",
            dob       = "01/01/2000",
            email     = "john@gmail.com"
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(true, "user added to database success")
            null
        }.`when`(repo).addUserToDatabase(eq("user_123"), any(), any())

        var successResult = false
        var messageResult = ""

        viewModel.addUserToDatabase("user_123", user) { success, message ->
            successResult = success
            messageResult = message
        }

        assertTrue(successResult)
        assertEquals("user added to database success", messageResult)
        verify(repo).addUserToDatabase(eq("user_123"), any(), any())
    }

    @Test
    fun addUserToDatabase_failure_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)
        val user = UserModel(id = "user_123")

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(false, "Failed to save user")
            null
        }.`when`(repo).addUserToDatabase(eq("user_123"), any(), any())

        var successResult = true

        viewModel.addUserToDatabase("user_123", user) { success, _ ->
            successResult = success
        }

        assertFalse(successResult)
    }

    // ── editProfile ───────────────────────────────────────────────────────────

    @Test
    fun editProfile_success_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        val updatedUser = UserModel(
            id        = "user_123",
            firstName = "Jane",
            lastName  = "Smith"
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(true, "Profile updated")
            null
        }.`when`(repo).editProfile(eq("user_123"), any(), any())

        var successResult = false

        viewModel.editProfile("user_123", updatedUser) { success, _ ->
            successResult = success
        }

        assertTrue(successResult)
        verify(repo).editProfile(eq("user_123"), any(), any())
    }

    // ── deleteAccount ─────────────────────────────────────────────────────────

    @Test
    fun deleteAccount_success_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Account deleted")
            null
        }.`when`(repo).deleteAccount(eq("user_123"), any())

        var messageResult = ""

        viewModel.deleteAccount("user_123") { _, message ->
            messageResult = message
        }

        assertEquals("Account deleted", messageResult)
        verify(repo).deleteAccount(eq("user_123"), any())
    }

    @Test
    fun deleteAccount_failure_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(false, "Failed to delete account")
            null
        }.`when`(repo).deleteAccount(eq("user_999"), any())

        var successResult = true

        viewModel.deleteAccount("user_999") { success, _ ->
            successResult = success
        }

        assertFalse(successResult)
    }
}