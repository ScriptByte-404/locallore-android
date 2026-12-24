# LocalLore - Forgot Password Test Plan

## Feature
Forgot Password Frontend

## Purpose
Document the expected behaviour of the Forgot Password screen.

## Test Cases

| ID | Test Scenario | Expected Result |
|---|---|---|
| FP-01 | Open Forgot Password from Login | Forgot Password screen opens |
| FP-02 | Submit an empty email | Empty email validation message appears |
| FP-03 | Submit an invalid email | Invalid email validation message appears |
| FP-04 | Enter a valid email | Email is accepted for submission |
| FP-05 | Submit a valid email | Firebase password reset request is sent |
| FP-06 | Wait for the request | Button displays Sending and is disabled |
| FP-07 | Firebase request succeeds | Success message is displayed |
| FP-08 | Firebase request fails | Error message is displayed |
| FP-09 | Select Back to Login | User returns to Login |
| FP-10 | Preview the screen | Forgot Password screen preview renders |

## Implementation Components

- Login.kt: Opens ForgotPasswordActivity.
- ForgotPassword.kt: Displays the email form and validates input.
- UserViewModel.kt: Handles the password reset request.
- UserRepo.kt: Defines the forgotPassword function.
- UserRepoImpl.kt: Sends the Firebase password reset email.

## Testing Status

The project previously completed a Gradle build successfully.

The actual Firebase email delivery and emulator interaction have not yet been tested.

## Safety

This document does not replace or modify existing project source code.
