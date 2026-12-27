
package com.example.locallore.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.locallore.model.UserModel
import com.example.locallore.repo.UserRepo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ForgotPasswordViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private class FakeUserRepo : UserRepo {

        var resetSuccess = true
        var resetMessage = ""
        var receivedEmail = ""
        var deferCallback = false
        var pendingCallback: ((Boolean, String) -> Unit)? = null
        var shouldThrowException = false
        var throwExceptionWithoutMessage = false

        override fun forgotPassword(
            email: String,
            callback: (Boolean, String) -> Unit
        ) {
            receivedEmail = email

            if (throwExceptionWithoutMessage) {
                throw IllegalStateException()
            }

            if (shouldThrowException) {
                throw IllegalStateException("Network unavailable")
            }

            if (deferCallback) {
                pendingCallback = callback
            } else {
                callback(resetSuccess, resetMessage)
            }
        }

        override fun login(
            email: String,
            password: String,
            role: String,
            callback: (Boolean, String) -> Unit
        ) {}

        override fun register(
            fullName: String,
            email: String,
            password: String,
            role: String,
            callback: (Boolean, String, String) -> Unit
        ) {}

        override fun addUserToDatabase(
            id: String,
            model: UserModel,
            callback: (Boolean, String) -> Unit
        ) {}

        override fun editProfile(
            userId: String,
            model: UserModel,
            callback: (Boolean, String) -> Unit
        ) {}

        override fun deleteProfile(
            userId: String,
            callback: (Boolean, String) -> Unit
        ) {}

        override fun getUserById(
            id: String,
            callback: (Boolean, String, UserModel?) -> Unit
        ) {}

        override fun getAllUsers(
            callback: (Boolean, String, List<UserModel>?) -> Unit
        ) {}

        override fun logout(
            callback: (Boolean, String) -> Unit
        ) {}
    }

    @Test
    fun forgotPassword_success_returnsSuccessMessage() {
        val repository = FakeUserRepo()
        repository.resetSuccess = true
        repository.resetMessage = "Reset link sent"

        val viewModel = UserViewModel(repository)

        viewModel.forgetPassword("student@example.com") { success, message ->
            assertTrue(success)
            assertEquals("Reset link sent", message)
        }
    }

    @Test
    fun forgotPassword_failure_returnsErrorMessage() {
        val repository = FakeUserRepo()
        repository.resetSuccess = false
        repository.resetMessage = "Email not found"

        val viewModel = UserViewModel(repository)

        viewModel.forgetPassword("student@example.com") { success, message ->
            assertFalse(success)
            assertEquals("Email not found", message)
        }
    }

    @Test
    fun forgotPassword_passesCorrectEmailToRepository() {
        val repository = FakeUserRepo()
        val viewModel = UserViewModel(repository)
        val email = "student@example.com"

        viewModel.forgetPassword(email) { _, _ -> }

        assertEquals(email, repository.receivedEmail)
    }

    @Test
    fun forgotPassword_updatesLoadingState() {
        val repository = FakeUserRepo()
        repository.deferCallback = true

        val viewModel = UserViewModel(repository)

        viewModel.forgetPassword("student@example.com") { _, _ -> }

        assertTrue(viewModel.loading.value == true)

        repository.pendingCallback?.invoke(true, "Reset link sent")

        assertFalse(viewModel.loading.value == true)
    }

    @Test
    fun forgotPassword_repositoryException_returnsErrorAndStopsLoading() {
        val repository = FakeUserRepo()
        repository.shouldThrowException = true

        val viewModel = UserViewModel(repository)

        viewModel.forgetPassword("student@example.com") { success, message ->
            assertFalse(success)
            assertEquals("Network unavailable", message)
        }

        assertFalse(viewModel.loading.value == true)
    }

    @Test
    fun forgotPassword_exceptionWithoutMessage_returnsFallbackMessage() {
        val repository = FakeUserRepo()
        repository.throwExceptionWithoutMessage = true

        val viewModel = UserViewModel(repository)

        viewModel.forgetPassword("student@example.com") { success, message ->
            assertFalse(success)
            assertEquals("Something went wrong", message)
        }

        assertFalse(viewModel.loading.value == true)
    }
}
