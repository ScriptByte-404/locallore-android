package com.example.locallore.view

import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locallore.repo.UserRepoImpl
import com.example.locallore.view.theme.ForestGreen
import com.example.locallore.view.theme.WarmBeige
import com.example.locallore.viewmodel.UserViewModel

class ForgotPasswordActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel = remember { UserViewModel(UserRepoImpl()) }
            val loading by viewModel.loading.observeAsState(false)
            ForgotPasswordScreen(
                onBack = { finish() },
                isSending = loading,
                onSend = { email, result -> viewModel.forgetPassword(email, result) }
            )
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit = {},
    isSending: Boolean = false,
    onSend: (String, (Boolean, String) -> Unit) -> Unit = { _, _ -> }
) {
    var email by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val viewModel = if (!isPreview) remember { UserViewModel(UserRepoImpl()) } else null

    Scaffold(containerColor = WarmBeige) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text("Forgot password?", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Enter your email and we will send you a reset link.", color = Color.Gray)
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                isError = error.isNotEmpty(),
                supportingText = { if (error.isNotEmpty()) Text(error) }
            )
            Button(
                onClick = {
                    message = ""
                    if (Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                        error = ""
                        onSend(email.trim()) { success, msg ->
                            if (success) message = msg else error = msg
                        }
                    } else {
                        error = "Enter a valid email"
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSending
            ) {
                Text(if (isSending) "Sending..." else "Send reset link")
            }

            if (message.isNotEmpty()) {
                Text(message, color = ForestGreen)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ForgotPasswordPreview() {
    ForgotPasswordScreen()
}