package view

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
private val TitleColor = Color(0xFF1B1B1B)           // "Saved stories" title
private val BodyGray = Color(0xFF6B6B6B)             // description text
private val IconBgGreen = Color(0xFFD6E8DC)          // light green circle behind icon
private val BookmarkIconGreen = Color(0xFF2E5339)    // bookmark icon tint
private val OrangeDot = Color(0xFFE8913A)            // orange notification dot
private val ButtonGreen = Color(0xFF2E5339)          // "Explore stories" button
private val NavBarBackground = Color(0xFFFAF6F1)
private val NavBarSelected = Color(0xFF2E5339)
private val NavBarUnselected = Color(0xFF9E9E9E)
private val NavBarIndicator = Color(0xFFD6E8DC)      // pill behind selected icon

// ── Activity ───────────────────────────────────────────────────────────────
class SavedEmptyActivity : ComponentActivity() {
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
                SavedEmptyScreen()
            }
        }
    }
}

// ── Main screen composable ─────────────────────────────────────────────────
@Composable
fun SavedEmptyScreen() {
    Scaffold(
        containerColor = ScreenBackground,
        bottomBar = { SavedEmptyBottomBar() }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // ── Title ──
            Text(
                text = "Saved stories",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TitleColor
            )

            // ── Centered empty-state content ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // ── Bookmark icon with green circle background + orange dot ──
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(88.dp)
                ) {
                    // Green circle background
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(
                                color = IconBgGreen,
                                shape = RoundedCornerShape(20.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(id = R.drawable.ic_bookmark_outlined),
                            contentDescription = "Bookmark",
                            tint = BookmarkIconGreen,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    // Orange notification dot at top-right
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = (-4).dp, y = 8.dp)
                            .background(
                                color = OrangeDot,
                                shape = CircleShape
                            )
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // ── Heading text ──
                Text(
                    text = "Your next discovery\nawaits",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleColor,
                    textAlign = TextAlign.Center,
                    lineHeight = 32.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // ── Description text ──
                Text(
                    text = "Save the stories you love and find them\nhere whenever you want to return.",
                    fontSize = 14.sp,
                    color = BodyGray,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                // ── "Explore stories" button ──
                Button(
                    onClick = { },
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
                        text = "Explore stories",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ── Bottom navigation bar ──────────────────────────────────────────────────
@Composable
fun SavedEmptyBottomBar() {
    NavigationBar(
        containerColor = NavBarBackground,
        tonalElevation = 0.dp
    ) {
        // Home
        NavigationBarItem(
            selected = false,
            onClick = { },
            icon = {
                Icon(
                    imageVector = ImageVector.vectorResource(id = R.drawable.ic_home_outlined),
                    contentDescription = "Home",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text("Home", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NavBarSelected,
                unselectedIconColor = NavBarUnselected,
                selectedTextColor = NavBarSelected,
                unselectedTextColor = NavBarUnselected,
                indicatorColor = NavBarIndicator
            )
        )

        // Search
        NavigationBarItem(
            selected = false,
            onClick = { },
            icon = {
                Icon(
                    imageVector = ImageVector.vectorResource(id = R.drawable.ic_search_outlined),
                    contentDescription = "Search",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text("Search", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NavBarSelected,
                unselectedIconColor = NavBarUnselected,
                selectedTextColor = NavBarSelected,
                unselectedTextColor = NavBarUnselected,
                indicatorColor = NavBarIndicator
            )
        )

        // Saved (selected)
        NavigationBarItem(
            selected = true,
            onClick = { },
            icon = {
                Icon(
                    imageVector = ImageVector.vectorResource(id = R.drawable.ic_bookmark_outlined),
                    contentDescription = "Saved",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text("Saved", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NavBarSelected,
                unselectedIconColor = NavBarUnselected,
                selectedTextColor = NavBarSelected,
                unselectedTextColor = NavBarUnselected,
                indicatorColor = NavBarIndicator
            )
        )

        // Profile
        NavigationBarItem(
            selected = false,
            onClick = { },
            icon = {
                Icon(
                    imageVector = ImageVector.vectorResource(id = R.drawable.ic_person_outlined),
                    contentDescription = "Profile",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text("Profile", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NavBarSelected,
                unselectedIconColor = NavBarUnselected,
                selectedTextColor = NavBarSelected,
                unselectedTextColor = NavBarUnselected,
                indicatorColor = NavBarIndicator
            )
        )
    }
}

// ── Preview ────────────────────────────────────────────────────────────────
@Preview(
    showBackground = true,
    device = "id:pixel_5",
    showSystemUi = true
)
@Composable
fun SavedEmptyScreenPreview() {
    LocalloreTheme(dynamicColor = false) {
        SavedEmptyScreen()
    }
}
