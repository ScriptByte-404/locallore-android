package com.example.locallore.view.profile

import com.example.locallore.R
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locallore.view.components.BottomTab
import com.example.locallore.view.components.CategoryChip
import com.example.locallore.view.components.LL
import com.example.locallore.view.components.LocalLoreBottomBar

@Composable
fun ProfileScreen(
    name: String = "Claire Bennett",
    role: String = "Contributor",
    submitted: Int = 3,
    saved: Int = 2,
    comments: Int = 12,
    @DrawableRes avatarRes: Int? = null,
    showBottomBar: Boolean = true,
    onMySubmissions: () -> Unit = {},
    onSavedStories: () -> Unit = {},
    onSettings: () -> Unit = {},
    onLogout: () -> Unit = {},
    onTabSelected: (BottomTab) -> Unit = {}
) {
    Scaffold(
        containerColor = LL.Cream,
        bottomBar = { if (showBottomBar) LocalLoreBottomBar(BottomTab.Profile, onTabSelected) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Profile", style = LL.heading(32),
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            )
            Spacer(Modifier.height(28.dp))

            Box(
                Modifier.size(90.dp).clip(CircleShape).background(LL.GreenSoft)
            ) {
                if (avatarRes != null) {
                    Image(
                        painterResource(avatarRes), contentDescription = "$name profile photo",
                        contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(name, style = LL.heading(28), textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            CategoryChip(role)
            Spacer(Modifier.height(24.dp))

            StatsCard(submitted, saved, comments)
            Spacer(Modifier.height(16.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = LL.Card),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    ProfileMenuRow(R.drawable.submissions, "My submissions", onClick = onMySubmissions)
                    MenuDivider()
                    ProfileMenuRow(R.drawable.saved, "Saved stories", onClick = onSavedStories)
                    MenuDivider()
                    ProfileMenuRow(R.drawable.settings, "Settings", onClick = onSettings)
                    MenuDivider()
                    ProfileMenuRow(
                        R.drawable.logout, "Log out",
                        tint = LL.Red, textColor = LL.Red, onClick = onLogout
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatsCard(submitted: Int, saved: Int, comments: Int) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = LL.Card),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Stat(submitted, "Submitted", Modifier.weight(1f))
            VerticalDivider(color = LL.Divider, modifier = Modifier.fillMaxHeight())
            Stat(saved, "Saved", Modifier.weight(1f))
            VerticalDivider(color = LL.Divider, modifier = Modifier.fillMaxHeight())
            Stat(comments, "Comments", Modifier.weight(1f))
        }
    }
}

@Composable
private fun Stat(value: Int, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), style = LL.heading(22).copy(color = LL.Green))
        Spacer(Modifier.height(4.dp))
        Text(label, color = LL.Muted, fontSize = 14.sp)
    }
}

@Composable
private fun ProfileMenuRow(
    @DrawableRes icon: Int,
    label: String,
    tint: Color = LL.Green,
    textColor: Color = LL.Ink,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, color = textColor, fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Icon(painterResource(R.drawable.chevronright), contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun MenuDivider() =
    HorizontalDivider(color = LL.Divider, modifier = Modifier.padding(start = 56.dp, end = 20.dp))

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
private fun ProfilePreview() = ProfileScreen()