package com.example.locallore.view

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locallore.R
import com.example.locallore.model.UserModel
import com.example.locallore.view.profile.ProfileScreen
import com.example.locallore.view.profile.SettingsActivity
import com.example.locallore.view.search.SearchRoute
import com.example.locallore.view.theme.ForestGreen
import com.example.locallore.view.theme.BackgroundColor
import com.example.locallore.view.theme.LocalLOreTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class HomePageActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            LocalLOreTheme(dynamicColor = false) {
                HomePage()
            }
        }
    }
}

private enum class HomeTab { Home, Search, Map, Saved, Profile }

@Composable
fun HomePage() {
    val context = LocalContext.current
    val activity = context as? Activity
    val isPreview = LocalInspectionMode.current

    val currentUser = remember(isPreview) {
        if (isPreview) null else runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
    }
    val uid = currentUser?.uid
    val prefs = remember(context, isPreview) {
        if (isPreview) null else context.getSharedPreferences("locallore_auth", Context.MODE_PRIVATE)
    }
    val cachedName = remember(uid, prefs) {
        if (uid != null && prefs?.getString("saved_uid", null) == uid) {
            prefs.getString("user_full_name", null)?.takeIf { it.isNotBlank() }
        } else {
            null
        }
    }
    val cachedRole = remember(uid, prefs) {
        if (uid != null && prefs?.getString("saved_uid", null) == uid) {
            prefs.getString("user_role", null)?.takeIf { it.isNotBlank() }
        } else {
            null
        }
    }

    var userName by remember(uid) {
        mutableStateOf(
            cachedName
                ?: currentUser?.displayName?.takeIf { it.isNotBlank() }
                ?: "User"
        )
    }
    var userRole by remember(uid) {
        mutableStateOf(cachedRole ?: "Contributor")
    }

    LaunchedEffect(uid) {
        if (!isPreview && uid != null) {
            runCatching {
                FirebaseDatabase.getInstance()
                    .getReference("users")
                    .child(uid)
                    .get()
                    .addOnSuccessListener { snapshot ->
                        val model = snapshot.getValue(UserModel::class.java)
                        val fullName = model?.fullName?.trim()?.takeIf { it.isNotEmpty() }
                        val role = model?.role?.trim()?.takeIf { it.isNotEmpty() }
                        if (fullName != null) userName = fullName
                        if (role != null) userRole = role
                        if (fullName != null || role != null) {
                            prefs?.edit()?.apply {
                                putString("saved_uid", uid)
                                if (fullName != null) putString("user_full_name", fullName)
                                if (role != null) putString("user_role", role)
                                apply()
                            }
                        }
                    }
            }
        }
    }

    val settingsPrefs = remember(context, isPreview) {
        if (isPreview) null else context.getSharedPreferences("locallore_settings", Context.MODE_PRIVATE)
    }
    var mapTerrain by remember {
        mutableStateOf(settingsPrefs?.getBoolean("map_terrain", false) ?: false)
    }

    val settingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (uid != null && prefs?.getString("saved_uid", null) == uid) {
            prefs.getString("user_full_name", null)?.takeIf { it.isNotBlank() }?.let { userName = it }
            prefs.getString("user_role", null)?.takeIf { it.isNotBlank() }?.let { userRole = it }
        }
        mapTerrain = settingsPrefs?.getBoolean("map_terrain", false) ?: false
    }

    var selectedTab by remember { mutableStateOf(HomeTab.Home) }
    var searching by remember { mutableStateOf("") }

    BackHandler(enabled = selectedTab != HomeTab.Home) {
        selectedTab = HomeTab.Home
    }

    Scaffold(
        containerColor = BackgroundColor,
        bottomBar = {
            Surface(color = BackgroundColor) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(color = Color(0xFFE6E2DA))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HomeBottomNavItem(
                            iconRes = R.drawable.baseline_home_24,
                            label = "Home",
                            selected = selectedTab == HomeTab.Home,
                            onClick = { selectedTab = HomeTab.Home },
                            modifier = Modifier.weight(1f)
                        )
                        HomeBottomNavItem(
                            iconRes = R.drawable.baseline_search_24,
                            label = "Search",
                            selected = selectedTab == HomeTab.Search,
                            onClick = { selectedTab = HomeTab.Search },
                            modifier = Modifier.weight(1f)
                        )
                        HomeBottomNavItem(
                            iconRes = R.drawable.baseline_map_24,
                            label = "Map",
                            selected = selectedTab == HomeTab.Map,
                            onClick = { selectedTab = HomeTab.Map },
                            modifier = Modifier.weight(1f)
                        )
                        HomeBottomNavItem(
                            iconRes = R.drawable.baseline_bookmark_24,
                            label = "Saved",
                            selected = selectedTab == HomeTab.Saved,
                            onClick = { selectedTab = HomeTab.Saved },
                            modifier = Modifier.weight(1f)
                        )
                        HomeBottomNavItem(
                            iconRes = R.drawable.profile,
                            label = "Profile",
                            selected = selectedTab == HomeTab.Profile,
                            onClick = { selectedTab = HomeTab.Profile },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            when (selectedTab) {
                HomeTab.Home -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = BackgroundColor)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {

        Text(
            "LocalLore",
            fontSize = 16.sp,
            color = ForestGreen,
            modifier = Modifier.padding(bottom = 10.dp),
            fontWeight = FontWeight.Medium
        )

        Text(
            "Welcome, $userName",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        Text(
            "Stories rooted in every street.",
            fontSize = 16.sp,
            color = ForestGreen,
            modifier = Modifier.padding(bottom = 10.dp),
            fontWeight = FontWeight.Medium
        )

        OutlinedTextField(
            value = searching,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = ForestGreen.copy(alpha = 0.1f),
                focusedBorderColor = ForestGreen.copy(alpha = 0.1f)
            ),
            placeholder = { Text("Search places, stories, traditions ...") },
            onValueChange = { searching = it },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { selectedTab = HomeTab.Search }),
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.baseline_search_24),
                    contentDescription = "Search"
                )
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(state = rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { /*TODO*/ },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen,
                    contentColor = Color.White
                )
            ) {
                Text(
                    "Places",
                    textAlign = TextAlign.Center
                )
            }

            Button(
                onClick = { /*TODO*/ },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen,
                    contentColor = Color.White
                )
            ) {
                Text(
                    "Festivals",
                    textAlign = TextAlign.Center
                )
            }

            Button(
                onClick = { /*TODO*/ },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen,
                    contentColor = Color.White
                )
            ) {
                Text(
                    "Traditions",
                    textAlign = TextAlign.Center
                )
            }

            Button(
                onClick = { /*TODO*/ },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen,
                    contentColor = Color.White
                )
            ) {
                Text(
                    "Events",
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                "Saved Stories",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )

            Button(
                onClick = { selectedTab = HomeTab.Saved },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                )
            ) {
                Text(
                    "See all",
                    color = ForestGreen,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        EmptyStoriesCard(
            title = "No saved stories yet",
            subtitle = "Stories you bookmark will appear here."
        )

        Spacer(modifier = Modifier.height(15.dp))

        Text("Latest Stories"
            , fontSize = 20.sp
            , fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(10.dp))

        EmptyStoriesCard(
            title = "No stories yet",
            subtitle = "New community stories will appear here once published."
        )
                    }
                }

                HomeTab.Search -> SearchRoute(
                    showBottomBar = false,
                    onHelpClick = {
                        Toast.makeText(context, "Search stories by place, category, or keyword", Toast.LENGTH_SHORT).show()
                    },
                    onFiltersClick = {
                        Toast.makeText(context, "Use the type and distance chips above", Toast.LENGTH_SHORT).show()
                    }
                )

                HomeTab.Map -> MapScreen(
                    stories = emptyList(),
                    initialTerrain = mapTerrain,
                    onOpenStory = { story ->
                        Toast.makeText(context, "Open story: ${story.title}", Toast.LENGTH_SHORT).show()
                    }
                )

                HomeTab.Saved -> SavedStoriesScreen(
                    showBottomBar = false,
                    onExploreClick = { selectedTab = HomeTab.Home }
                )

                HomeTab.Profile -> ProfileScreen(
                    name = userName,
                    role = userRole,
                    submitted = 0,
                    saved = 0,
                    comments = 0,
                    showBottomBar = false,
                    onMySubmissions = {
                        context.startActivity(Intent(context, MySubmissionsActivity::class.java))
                    },
                    onSavedStories = { selectedTab = HomeTab.Saved },
                    onSettings = {
                        val intent = Intent(context, SettingsActivity::class.java).apply {
                            putExtra(SettingsActivity.EXTRA_USER_NAME, userName)
                            putExtra(SettingsActivity.EXTRA_USER_ROLE, userRole)
                        }
                        settingsLauncher.launch(intent)
                    },
                    onLogout = {
                        if (!isPreview) {
                            runCatching { FirebaseAuth.getInstance().signOut() }
                            prefs?.edit()
                                ?.putBoolean("remember_me", false)
                                ?.remove("saved_email")
                                ?.remove("saved_uid")
                                ?.remove("user_full_name")
                                ?.remove("user_role")
                                ?.apply()
                        }
                        context.startActivity(Intent(context, LoginActivity::class.java))
                        activity?.finish()
                    }
                )
            }
        }
    }
}

@Composable
private fun EmptyStoriesCard(
    title: String,
    subtitle: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1E2420)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = Color(0xFF6B726D)
            )
        }
    }
}

@Composable
private fun HomeBottomNavItem(
    iconRes: Int,
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) ForestGreen else Color(0xFF5F6A65)
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomePagePreview() {
    HomePage()
}
