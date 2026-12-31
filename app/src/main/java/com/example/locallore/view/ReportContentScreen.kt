
package com.example.locallore.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locallore.view.theme.ForestGreen
import com.example.locallore.view.theme.WarmBeige

@Composable
fun ReportContentScreen(
    contentTitle: String = "Story",
    onBack: () -> Unit = {},
    onSubmitReport: (
        String,
        String,
        (Boolean, String) -> Unit
    ) -> Unit = { _, _, callback ->
        callback(false, "Report submission is not connected yet.")
    }
) {
    val reportReasons = listOf(
        "Spam or misleading content",
        "Harassment or bullying",
        "Hate speech or discrimination",
        "False or misleading information",
        "Inappropriate content",
        "Other"
    )

    var selectedReason by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("") }
    var isSubmitted by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmBeige.copy(alpha = 0.25f))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Top
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }

        Text(
            text = "Report Content",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = ForestGreen
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Help us keep LocalLore safe. Choose a reason for reporting this content.",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Content: $contentTitle",
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Why are you reporting this content?",
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        reportReasons.forEach { reason ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .background(
                        color = if (selectedReason == reason) {
                            ForestGreen.copy(alpha = 0.12f)
                        } else {
                            Color.Transparent
                        },
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable(enabled = !isSubmitted && !isSubmitting) {
                        selectedReason = reason
                        errorMessage = ""
                        statusMessage = ""
                    }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selectedReason == reason,
                    enabled = !isSubmitted && !isSubmitting,
                    onClick = {
                        selectedReason = reason
                        errorMessage = ""
                        statusMessage = ""
                    }
                )

                Text(
                    text = reason,
                    modifier = Modifier.padding(start = 8.dp),
                    fontSize = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Additional details (optional)",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        OutlinedTextField(
            value = details,
            onValueChange = {
                if (!isSubmitted && !isSubmitting && it.length <= 500) {
                    details = it
                    statusMessage = ""
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            placeholder = {
                Text("Explain the issue if you want to...")
            },
            minLines = 3,
            maxLines = 5,
            shape = RoundedCornerShape(12.dp),
            readOnly = isSubmitted || isSubmitting
        )

        Text(
            text = "${details.length}/500 characters",
            modifier = Modifier
                .align(Alignment.End)
                .padding(top = 4.dp),
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (statusMessage.isNotEmpty()) {
            Text(
                text = statusMessage,
                color = ForestGreen,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            enabled = !isSubmitted && !isSubmitting,
            onClick = {
                if (selectedReason.isBlank()) {
                    errorMessage = "Please select a reason before submitting."
                    statusMessage = ""
                } else {
                    errorMessage = ""
                    statusMessage = ""
                    isSubmitting = true

                    onSubmitReport(
                        selectedReason,
                        details.trim()
                    ) { success, message ->

                        isSubmitting = false
                        statusMessage = message

                        if (success) {
                            isSubmitted = true
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = when {
                    isSubmitted -> "Report Submitted"
                    isSubmitting -> "Submitting..."
                    else -> "Submit Report"
                },
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Your report should be honest and based on the content you are reporting.",
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ReportContentScreenPreview() {
    ReportContentScreen()
}
