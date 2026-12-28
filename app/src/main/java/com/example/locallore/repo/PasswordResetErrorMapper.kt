package com.example.locallore.repo

internal fun passwordResetErrorMessage(errorCode: String?): String {
    return when (errorCode) {
        "ERROR_INVALID_EMAIL" ->
            "Please enter a valid email address."

        "ERROR_TOO_MANY_REQUESTS" ->
            "Too many attempts. Please try again later."

        "ERROR_NETWORK_REQUEST_FAILED" ->
            "Check your internet connection and try again."

        else ->
            "Unable to send the reset link. Please try again."
    }
}
