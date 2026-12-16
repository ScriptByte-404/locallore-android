package com.example.locallore.view.admin

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import com.example.locallore.R
import com.example.locallore.view.components.CategoryChip
import com.example.locallore.view.components.LL

@Composable
fun AdminProfileScreen(
    name: String = "Arthur Hayes",
    role: String = "Community curator",
    @DrawableRes avatarRes: Int? = null,
    onBack: () -> Unit = {},
    onReviewQueue: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    Scaffold(containerColor = LL.Cream) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(painterResource(R.drawable.leftarrow), "Back", tint = LL.Green, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(4.dp))
                Text("Admin profile", style = LL.heading(30))
            }
            Spacer(Modifier.height(24.dp))

            // Avatar, name, role
            Box(Modifier.size(90.dp).clip(CircleShape).background(LL.GreenSoft)) {
                if (avatarRes != null) {
                    Image(
                        painterResource(avatarRes), "$name profile photo",
                        contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(name, style = LL.heading(28))
            Spacer(Modifier.height(12.dp))
            CategoryChip(role)
            Spacer(Modifier.height(28.dp))

            // Preserve with care card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = LL.Card),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.shield), null, tint = LL.Green, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Preserve with care", style = LL.heading(22))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Review community stories, check sources and help contributors share local history with confidence.",
                        color = LL.Muted, fontSize = 15.sp, lineHeight = 22.sp
                    )
                }
            }
            Spacer(Modifier.height(24.dp))

            // Review queue row
            Card(
                onClick = onReviewQueue,
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = LL.Card),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(painterResource(R.drawable.submissions), null, tint = LL.Green, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(16.dp))
                    Text(
                        "Review queue", color = LL.Ink, fontSize = 16.sp,
                        fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f)
                    )
                    Icon(painterResource(R.drawable.chevronright), null, tint = LL.Green, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.height(20.dp))

            // Log out
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, LL.Red),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LL.Red)
            ) {
                Icon(painterResource(R.drawable.logout), null, tint = LL.Red, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(12.dp))
                Text("Log out", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
private fun AdminProfilePreview() = AdminProfileScreen()