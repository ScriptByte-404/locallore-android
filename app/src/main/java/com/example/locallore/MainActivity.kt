package com.example.locallore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.locallore.ui.theme.LocalLOreTheme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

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
                    var isAdminLogin by remember { mutableStateOf(false) }

                    if (isAdminLogin) {
                        AdminLoginScreen(
                            onUseReaderAccountClick = { isAdminLogin = false }
                        )
                    } else {
                        LoginScreen(
                            onAdminClick = { isAdminLogin = true }
                        )
                    }
                }
            }
        }
    }
}
