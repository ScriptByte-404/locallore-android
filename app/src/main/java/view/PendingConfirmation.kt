package view

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locallore.R
import com.example.locallore.ui.theme.LocalloreTheme

// ── Color palette matching the design ──────────────────────────────────────
private val ScreenBackground = Color(0xFFFAF6F1)   // warm off-white / cream
private val DarkGreen = Color(0xFF2E5339)            // heading & accent green
private val SubtitleGreen = Color(0xFF4A7C59)        // subtitle / body text
private val CardBackground = Color.White             // pending review card
private val PendingOrange = Color(0xFFE8913A)        // clock icon tint
private val PendingTitle = Color(0xFF1B1B1B)         // "Pending review"
private val PendingBody = Color(0xFF7A7A7A)          // card body text
private val ButtonGreen = Color(0xFF2E5339)          // "View my submissions" button
private val OutlinedButtonBorder = Color(0xFF2E5339) // "Back to home" border
private val OutlinedButtonText = Color(0xFF2E5339)   // "Back to home" text

// ── Activity ───────────────────────────────────────────────────────────────
class PendingConfirmationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )
        setContent {
            LocalloreTheme(dynamicColor = false) {
                PendingConfirmationScreen()
            }
        }
    }
}

// ── Main screen composable ─────────────────────────────────────────────────
@Composable
fun PendingConfirmationScreen() {
    val context = LocalContext.current

    Scaffold(
        containerColor = ScreenBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            // ── Illustration: book with plant & checkmark ──
            Image(
                painter = painterResource(id = R.drawable.il_book_plant),
                contentDescription = "Book with plant illustration",
                modifier = Modifier.size(180.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── Thank you heading ──
            Text(
                text = "Thank you for sharing\nlocal lore",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen,
                textAlign = TextAlign.Center,
                lineHeight = 34.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ── Subtitle / description ──
            Text(
                text = "Your story helps keep our shared history alive.\nA community curator will review it soon.",
                fontSize = 14.sp,
                color = SubtitleGreen,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            // ── Pending review card ──
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Clock icon
                    Icon(
                        imageVector = ImageVector.vectorResource(id = R.drawable.ic_clock_outlined),
                        contentDescription = "Pending",
                        tint = PendingOrange,
                        modifier = Modifier.size(28.dp)
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    // Text column
                    Column {
                        Text(
                            text = "Pending review",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PendingTitle
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "We'll let you know when it's published.",
                            fontSize = 13.sp,
                            color = PendingBody
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── "View my submissions" button ──
            Button(
                onClick = {
                    context.startActivity(
                        Intent(context, MySubmissionsActivity::class.java)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ButtonGreen,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "View my submissions",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── "Back to home" outlined button ──
            OutlinedButton(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, OutlinedButtonBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = OutlinedButtonText
                )
            ) {
                Text(
                    text = "Back to home",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ── Preview ────────────────────────────────────────────────────────────────
@Preview(
    showBackground = true,
    device = "id:pixel_5",
    showSystemUi = true
)
@Composable
fun PendingConfirmationScreenPreview() {
    LocalloreTheme(dynamicColor = false) {
        PendingConfirmationScreen()
    }
}
