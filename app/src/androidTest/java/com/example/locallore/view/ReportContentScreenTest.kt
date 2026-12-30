
package com.example.locallore.view

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReportContentScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun reportScreenDisplaysCorrectContent() {
        composeTestRule.setContent {
            ReportContentScreen(contentTitle = "Test Story")
        }

        composeTestRule.onNodeWithText("Report Content")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Content: Test Story")
            .assertIsDisplayed()
    }

    @Test
    fun allSixReportReasonsAreDisplayed() {
        composeTestRule.setContent {
            ReportContentScreen()
        }

        val reasons = listOf(
            "Spam or misleading content",
            "Harassment or bullying",
            "Hate speech or discrimination",
            "False or misleading information",
            "Inappropriate content",
            "Other"
        )

        reasons.forEach { reason ->
            composeTestRule.onNodeWithText(reason)
                .assertIsDisplayed()
        }
    }

    @Test
    fun submittingWithoutReasonShowsValidationMessage() {
        composeTestRule.setContent {
            ReportContentScreen()
        }

        composeTestRule.onNodeWithText("Submit Report")
            .performClick()

        composeTestRule.onNodeWithText(
            "Please select a reason before submitting."
        ).assertIsDisplayed()
    }
}
