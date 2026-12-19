package view

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import viewModel.SavedStoriesViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locallore.R
import com.example.locallore.ui.theme.LocalloreTheme

// ── Color palette matching the design ──────────────────────────────────────
private val ScreenBackground = Color(0xFFFAF6F1)   // warm off-white / cream
private val DarkGreen = Color(0xFF2E5339)            // heading & accent green
private val SubtitleGreen = Color(0xFF4A7C59)        // "2 stories kept close"
private val CardBackground = Color.White
private val CategoryGreen = Color(0xFF4A7C59)        // "PLACES" label
private val TitleColor = Color(0xFF1B1B1B)           // story title
private val MetaGray = Color(0xFF7A7A7A)             // location · read time
private val SavedLaterGray = Color(0xFF9E9E9E)       // "Saved for later"
private val BookmarkGreen = Color(0xFF2E5339)        // bookmark icon tint
private val NavBarBackground = Color(0xFFFAF6F1)
private val NavBarSelected = Color(0xFF2E5339)
private val NavBarUnselected = Color(0xFF9E9E9E)
private val NavBarIndicator = Color(0xFFD6E8DC)      // pill behind selected icon

// ── Data class for a saved story ───────────────────────────────────────────
data class SavedStory(
    val imageRes: Int,
    val category: String,
    val title: String,
    val location: String,
    val readTime: String
)

// ── Activity ───────────────────────────────────────────────────────────────
class SavedStoriesActivity : ComponentActivity() {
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
                SavedStoriesScreen()
            }
        }
    }
}

// ── Main screen composable ─────────────────────────────────────────────────
@Composable
fun SavedStoriesScreen(
    savedViewModel: SavedStoriesViewModel = viewModel()
) {
    val uiState by savedViewModel.uiState.collectAsState()

    val mappedStories = uiState.stories.map { item ->
        val imageRes = when (item.imageKey) {
            "town_hall_bell_foundry" -> R.drawable.story_town_hall_bell_foundry
            else -> R.drawable.story_old_stone_mill
        }
        SavedStory(
            imageRes = imageRes,
            category = item.category,
            title = item.title,
            location = item.location,
            readTime = item.readTime
        )
    }

    SavedStoriesContent(stories = mappedStories)
}

@Composable
fun SavedStoriesContent(stories: List<SavedStory>) {
    Scaffold(
        containerColor = ScreenBackground,
        bottomBar = { SavedStoriesBottomBar() }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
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

            Spacer(modifier = Modifier.height(8.dp))

            // ── Subtitle: "2  stories kept close" ──
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                        append("${stories.size}")
                    }
                    append("  stories kept close")
                },
                fontSize = 14.sp,
                color = SubtitleGreen
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ── Story cards ──
            stories.forEach { story ->
                SavedStoryCard(story)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// ── Individual story card ──────────────────────────────────────────────────
@Composable
fun SavedStoryCard(story: SavedStory) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                // ── Thumbnail ──
                Image(
                    painter = painterResource(id = story.imageRes),
                    contentDescription = story.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                Spacer(modifier = Modifier.width(14.dp))

                // ── Text content ──
                Column(modifier = Modifier.weight(1f)) {
                    // Category label
                    Text(
                        text = story.category,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CategoryGreen,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Story title
                    Text(
                        text = story.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TitleColor
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Location · Read time
                    Text(
                        text = "${story.location} · ${story.readTime}",
                        fontSize = 13.sp,
                        color = MetaGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── Bottom row: "Saved for later" + bookmark icon ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Saved for later",
                    fontSize = 12.sp,
                    color = SavedLaterGray
                )

                Icon(
                    imageVector = ImageVector.vectorResource(id = R.drawable.ic_bookmark_outlined),
                    contentDescription = "Bookmark",
                    tint = BookmarkGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

// ── Bottom navigation bar ──────────────────────────────────────────────────
@Composable
fun SavedStoriesBottomBar() {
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
fun SavedStoriesScreenPreview() {
    val sampleStories = listOf(
        SavedStory(
            imageRes = R.drawable.story_old_stone_mill,
            category = "PLACES",
            title = "The Old Stone Mill",
            location = "Cedar Creek",
            readTime = "4 min read"
        ),
        SavedStory(
            imageRes = R.drawable.story_town_hall_bell_foundry,
            category = "PLACES",
            title = "Town Hall Bell Foundry",
            location = "Civic Square",
            readTime = "5 min read"
        )
    )
    LocalloreTheme(dynamicColor = false) {
        SavedStoriesContent(stories = sampleStories)
    }
}
