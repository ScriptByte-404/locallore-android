package com.example.locallore.view.components

import androidx.annotation.DrawableRes
import androidx.compose.ui.res.painterResource
import com.example.locallore.R
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle

/** Design tokens taken from the Figma screens. Swap these for your existing theme colours if you already have them. */
object LL {
    val Cream = Color(0xFFFAF5EC)
    val Green = Color(0xFF1F4D3A)
    val GreenSoft = Color(0xFFE3EBDD)
    val Red = Color(0xFFA6241F)
    val Amber = Color(0xFFC98A2B)
    val Ink = Color(0xFF1E2420)
    val Muted = Color(0xFF6B726D)
    val Divider = Color(0xFFE6E2DA)
    val Card = Color.White

    // Replace FontFamily.Serif with Playfair Display / sans with Inter once added as Google Fonts.
    val Serif = FontFamily.Serif
    val Sans = FontFamily.SansSerif

    fun heading(size: Int) = TextStyle(
        fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = size.sp, color = Ink
    )
}

enum class BottomTab(val label: String, @DrawableRes val icon: Int) {
    Home("Home", R.drawable.home),
    Search("Search", R.drawable.search),
    Saved("Saved", R.drawable.saved),
    Profile("Profile", R.drawable.profile)
}

@Composable
fun LocalLoreBottomBar(selected: BottomTab, onSelect: (BottomTab) -> Unit) {
    NavigationBar(containerColor = LL.Cream, tonalElevation = 0.dp) {
        BottomTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                icon = { Icon(painterResource(tab.icon), contentDescription = tab.label, modifier = Modifier.size(24.dp)) },
                label = {
                    Text(
                        tab.label, fontSize = 12.sp,
                        fontWeight = if (tab == selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = LL.Green,
                    selectedTextColor = LL.Ink,
                    unselectedIconColor = LL.Muted,
                    unselectedTextColor = LL.Muted,
                    indicatorColor = LL.GreenSoft
                )
            )
        }
    }
}

@Composable
fun CategoryChip(text: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(50), color = LL.GreenSoft) {
        Text(
            text, color = LL.Green, fontSize = 13.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}