package com.example.locallore

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.locallore.ui.theme.LocalLOreTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LocalLOreTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White
                ) {
                    var currentScreen by remember { mutableStateOf("login") }

                    when (currentScreen) {
                        "admin_login" -> {
                            AdminLoginScreen(
                                onUseReaderAccountClick = { currentScreen = "login" }
                            )
                        }
                        "map" -> {
                            MapScreen(
                                onOpenStory = { story ->
                                    Toast.makeText(this, "Open story: ${story.title}", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                        else -> {
                            LoginScreen(
                                onAdminClick = { currentScreen = "admin_login" },
                                onGuestClick = { currentScreen = "map" },
                                onLoginClick = { _, _ -> currentScreen = "map" }
                            )
                        }
                    }
                }
            }
        }
    }
}
