package com.example.locallore.view

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locallore.view.theme.LocalLOreTheme
import com.google.firebase.auth.FirebaseAuth

private val SplashGreen = Color(0xFF1F4D3A)
private val SplashAmber = Color(0xFFD08C28)

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            LocalLOreTheme(dynamicColor = false) {
                SplashScreen(
                    onFinished = {
                        val prefs = getSharedPreferences("locallore_auth", Context.MODE_PRIVATE)
                        val rememberMe = prefs.getBoolean("remember_me", false)
                        val auth = runCatching { FirebaseAuth.getInstance() }.getOrNull()
                        val hasSession = auth?.currentUser != null

                        val nextActivity = if (rememberMe && hasSession) {
                            HomePageActivity::class.java
                        } else {
                            if (!rememberMe && hasSession) {
                                runCatching { auth?.signOut() }
                            }
                            LoginActivity::class.java
                        }
                        startActivity(Intent(this@SplashActivity, nextActivity))
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun SplashScreen(
    onFinished: () -> Unit = {},
    previewProgress: Float? = null
) {
    val animatedProgress = remember { Animatable(previewProgress ?: 0f) }

    LaunchedEffect(previewProgress) {
        if (previewProgress == null) {
            animatedProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1800, easing = FastOutSlowInEasing)
            )
            onFinished()
        }
    }

    val progress = previewProgress ?: animatedProgress.value

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SplashGreen)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Centered brand emblem, title, and tagline
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.11f))
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(24.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                SplashBookLogo(modifier = Modifier.size(54.dp))
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "LocalLore",
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Discover. Share. Preserve.",
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.3.sp
            )
        }

        // Bottom loading bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 52.dp)
                .width(136.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.25f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(SplashAmber)
            )
        }
    }
}

@Composable
private fun SplashBookLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = w * 0.06f

        // Small vertical amber bookmark/spark above the book spine
        drawLine(
            color = SplashAmber,
            start = Offset(w * 0.50f, h * 0.06f),
            end = Offset(w * 0.50f, h * 0.21f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )

        val bookStroke = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        // Left page
        val leftPage = Path().apply {
            moveTo(w * 0.50f, h * 0.42f)
            cubicTo(w * 0.40f, h * 0.34f, w * 0.24f, h * 0.34f, w * 0.12f, h * 0.38f)
            lineTo(w * 0.12f, h * 0.80f)
            cubicTo(w * 0.24f, h * 0.76f, w * 0.40f, h * 0.76f, w * 0.50f, h * 0.84f)
            close()
        }
        drawPath(path = leftPage, color = Color.White, style = bookStroke)

        // Right page
        val rightPage = Path().apply {
            moveTo(w * 0.50f, h * 0.42f)
            cubicTo(w * 0.60f, h * 0.34f, w * 0.76f, h * 0.34f, w * 0.88f, h * 0.38f)
            lineTo(w * 0.88f, h * 0.80f)
            cubicTo(w * 0.76f, h * 0.76f, w * 0.60f, h * 0.76f, w * 0.50f, h * 0.84f)
        }
        drawPath(path = rightPage, color = Color.White, style = bookStroke)

        // Text lines on the right page
        val lineStroke = Stroke(
            width = strokeWidth * 0.75f,
            cap = StrokeCap.Round
        )
        listOf(0.50f, 0.60f, 0.70f).forEach { yFrac ->
            val linePath = Path().apply {
                moveTo(w * 0.60f, h * yFrac)
                quadraticTo(w * 0.69f, h * (yFrac - 0.02f), w * 0.77f, h * yFrac)
            }
            drawPath(path = linePath, color = Color.White, style = lineStroke)
        }
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
fun SplashScreenPreview() {
    LocalLOreTheme(dynamicColor = false) {
        SplashScreen(previewProgress = 0.62f)
    }
}
