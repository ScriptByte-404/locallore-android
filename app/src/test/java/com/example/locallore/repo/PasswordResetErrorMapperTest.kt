package com.example.locallore.repo

import org.junit.Assert.assertEquals
import org.junit.Test

class PasswordResetErrorMapperTest {

    @Test
    fun invalidEmailReturnsHelpfulMessage() {
        val result = passwordResetErrorMessage("ERROR_INVALID_EMAIL")
        assertEquals("Please enter a valid email address.", result)
    }

    @Test
    fun tooManyRequestsReturnsHelpfulMessage() {
        val result = passwordResetErrorMessage("ERROR_TOO_MANY_REQUESTS")
        assertEquals("Too many attempts. Please try again later.", result)
    }

    @Test
    fun networkFailureReturnsHelpfulMessage() {
        val result = passwordResetErrorMessage("ERROR_NETWORK_REQUEST_FAILED")
        assertEquals("Check your internet connection and try again.", result)
    }

    @Test
    fun unknownErrorReturnsGenericMessage() {
        val result = passwordResetErrorMessage("UNKNOWN_ERROR")
        assertEquals("Unable to send the reset link. Please try again.", result)
    }

    @Test
    fun nullErrorReturnsGenericMessage() {
        val result = passwordResetErrorMessage(null)
        assertEquals("Unable to send the reset link. Please try again.", result)
    }
}