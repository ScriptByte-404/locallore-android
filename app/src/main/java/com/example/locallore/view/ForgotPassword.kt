package com.example.locallore.view

import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.locallore.repo.UserRepoImpl
import com.example.locallore.viewmodel.UserViewModel
import com.example.locallore.view.theme.LocalLOreTheme

private val ForgotDarkGreen = Color(0xFF1B4D3E)
private val ForgotCream = Color(0xFFF8F5EE)
private val ForgotGray = Color(0xFF6E7874)

class ForgotPasswordActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            LocalLOreTheme {
                ForgotPasswordScreen(
                    onBackToLogin = { finish() }
                )
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    onBackToLogin: () -> Unit = {},
    userViewModel: UserViewModel = remember {
        UserViewModel(UserRepoImpl())
    }
) {
    val context = LocalContext.current

    var email by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgotCream)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Forgot Password?",
            color = ForgotDarkGreen,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Enter your registered email address. We'll send you a password reset link.",
            color = ForgotGray,
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                emailError = null
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = emailError != null,
            label = { Text("Email address") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Email,
                    contentDescription = "Email"
                )
            },
            supportingText = {
                emailError?.let { error ->
                    Text(
                        text = error,
                        color = Color.Red
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ForgotDarkGreen,
                focusedTextColor = ForgotDarkGreen,
                unfocusedTextColor = ForgotDarkGreen,
                errorBorderColor = Color.Red,
                errorSupportingTextColor = Color.Red
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val trimmedEmail = email.trim()

                if (trimmedEmail.isEmpty()) {
                    emailError = "Please enter your email address"
                } else if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
                    emailError = "Please enter a valid email address"
                } else {
                    emailError = null
                    isSending = true

                    userViewModel.forgetPassword(trimmedEmail) { _, message ->
                        isSending = false

                        Toast.makeText(
                            context,
                            message,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !isSending,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ForgotDarkGreen
            )
        ) {
            Text(
                text = if (isSending) "Sending..." else "Send Reset Link",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onBackToLogin) {
            Text(
                text = "Back to Login",
                color = ForgotDarkGreen,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ForgotPasswordScreenPreview() {
    LocalLOreTheme {
        ForgotPasswordScreen()
    }
}