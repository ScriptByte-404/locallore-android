package com.example.locallore.view.profile

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locallore.R
import com.example.locallore.model.UserModel
import com.example.locallore.repo.UserRepoImpl
import com.example.locallore.view.LoginActivity
import com.example.locallore.view.components.LL
import com.example.locallore.view.theme.LocalLOreTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

private const val PREFS_AUTH = "locallore_auth"
private const val PREFS_SETTINGS = "locallore_settings"

class SettingsActivity : ComponentActivity() {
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

        val initialName = intent.getStringExtra(EXTRA_USER_NAME).orEmpty()
        val initialRole = intent.getStringExtra(EXTRA_USER_ROLE).orEmpty()

        setContent {
            LocalLOreTheme(dynamicColor = false) {
                SettingsScreen(
                    initialName = initialName.ifBlank { "User" },
                    initialRole = initialRole.ifBlank { "Contributor" },
                    onBack = { finish() },
                    onAccountDeleted = {
                        val intent = Intent(this, LoginActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }

    companion object {
        const val EXTRA_USER_NAME = "extra_user_name"
        const val EXTRA_USER_ROLE = "extra_user_role"
    }
}

@Composable
fun SettingsScreen(
    initialName: String = "Claire Bennett",
    initialRole: String = "Contributor",
    onBack: () -> Unit = {},
    onAccountDeleted: () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val isPreview = LocalInspectionMode.current

    val authPrefs = remember(context, isPreview) {
        if (isPreview) null else context.getSharedPreferences(PREFS_AUTH, Context.MODE_PRIVATE)
    }
    val settingsPrefs = remember(context, isPreview) {
        if (isPreview) null else context.getSharedPreferences(PREFS_SETTINGS, Context.MODE_PRIVATE)
    }
    val currentUser = remember(isPreview) {
        if (isPreview) null else runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
    }
    val userEmail = currentUser?.email ?: authPrefs?.getString("saved_email", null) ?: "Not signed in"

    var fullName by remember { mutableStateOf(initialName) }
    var role by remember { mutableStateOf(initialRole) }
    var rememberMe by remember { mutableStateOf(authPrefs?.getBoolean("remember_me", false) ?: false) }
    var terrainMap by remember { mutableStateOf(settingsPrefs?.getBoolean("map_terrain", false) ?: false) }
    var defaultRadiusLabel by remember {
        mutableStateOf(settingsPrefs?.getString("default_radius", "Within 2 mi") ?: "Within 2 mi")
    }
    var reviewAlerts by remember {
        mutableStateOf(settingsPrefs?.getBoolean("review_alerts", true) ?: true)
    }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showMapStyleDialog by remember { mutableStateOf(false) }
    var showRadiusDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    if (showEditProfileDialog) {
        EditProfileDialog(
            currentName = fullName,
            currentRole = role,
            onDismiss = { showEditProfileDialog = false },
            onSave = { newName, newRole ->
                val trimmed = newName.trim()
                if (trimmed.isEmpty()) {
                    Toast.makeText(context, "Full name cannot be empty", Toast.LENGTH_SHORT).show()
                    return@EditProfileDialog
                }
                showEditProfileDialog = false
                fullName = trimmed
                role = newRole
                val uid = currentUser?.uid
                if (uid != null && !isPreview) {
                    val updated = UserModel(
                        id = uid,
                        fullName = trimmed,
                        email = currentUser.email.orEmpty(),
                        role = newRole
                    )
                    runCatching { UserRepoImpl() }.getOrNull()?.editProfile(uid, updated) { success, msg ->
                        if (success) {
                            authPrefs?.edit()
                                ?.putString("saved_uid", uid)
                                ?.putString("user_full_name", trimmed)
                                ?.putString("user_role", newRole)
                                ?.apply()
                            activity?.setResult(Activity.RESULT_OK)
                            Toast.makeText(context, "Profile updated", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    Toast.makeText(context, "Profile updated locally", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (showMapStyleDialog) {
        val options = listOf("Standard (OpenStreetMap)" to false, "Terrain (OSM-FR)" to true)
        SingleChoiceDialog(
            title = "Default map style",
            options = options.map { it.first },
            selectedIndex = if (terrainMap) 1 else 0,
            onSelect = { idx ->
                terrainMap = options[idx].second
                settingsPrefs?.edit()?.putBoolean("map_terrain", terrainMap)?.apply()
                activity?.setResult(Activity.RESULT_OK)
                showMapStyleDialog = false
            },
            onDismiss = { showMapStyleDialog = false }
        )
    }

    if (showRadiusDialog) {
        val radiusChoices = listOf("Within 0.5 mi", "Within 1 mi", "Within 2 mi", "Within 5 mi", "Any distance")
        SingleChoiceDialog(
            title = "Default search radius",
            options = radiusChoices,
            selectedIndex = radiusChoices.indexOf(defaultRadiusLabel).coerceAtLeast(2),
            onSelect = { idx ->
                defaultRadiusLabel = radiusChoices[idx]
                settingsPrefs?.edit()?.putString("default_radius", defaultRadiusLabel)?.apply()
                showRadiusDialog = false
            },
            onDismiss = { showRadiusDialog = false }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = LL.Card,
            title = { Text("About LocalLore", style = LL.heading(20)) },
            text = {
                Text(
                    "LocalLore v1.0\n\nDiscover. Share. Preserve.\n\nShare neighbourhood history, landmarks, and personal memories with your community.",
                    color = LL.Muted,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close", color = LL.Green, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = LL.Card,
            title = { Text("Delete account?", style = LL.heading(20)) },
            text = {
                Text(
                    "This permanently removes your LocalLore profile ($userEmail) and signs you out.",
                    color = LL.Muted,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        val user = currentUser
                        if (user == null || isPreview) {
                            Toast.makeText(context, "No active signed-in user", Toast.LENGTH_SHORT).show()
                            return@TextButton
                        }
                        val uid = user.uid
                        runCatching {
                            FirebaseDatabase.getInstance().getReference("users").child(uid).removeValue()
                        }
                        user.delete().addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                authPrefs?.edit()?.clear()?.apply()
                                Toast.makeText(context, "Account deleted", Toast.LENGTH_SHORT).show()
                                onAccountDeleted()
                            } else {
                                Toast.makeText(
                                    context,
                                    task.exception?.localizedMessage ?: "Please log in again before deleting your account",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                ) {
                    Text("Delete", color = LL.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = LL.Green)
                }
            }
        )
    }

    Scaffold(containerColor = LL.Cream) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painterResource(R.drawable.leftarrow),
                        contentDescription = "Back",
                        tint = LL.Green,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text("Settings", style = LL.heading(30))
            }

            Spacer(Modifier.height(20.dp))

            SettingsSectionTitle("Account")
            SettingsCard {
                SettingsActionRow(
                    icon = Icons.Outlined.PersonOutline,
                    title = "Edit profile",
                    subtitle = "$fullName · $role",
                    onClick = { showEditProfileDialog = true }
                )
                SettingsDivider()
                SettingsActionRow(
                    icon = Icons.Outlined.LockReset,
                    title = "Reset password",
                    subtitle = "Send a reset link to $userEmail",
                    onClick = {
                        val email = currentUser?.email
                        if (email.isNullOrBlank()) {
                            Toast.makeText(context, "No email associated with this session", Toast.LENGTH_SHORT).show()
                        } else {
                            runCatching { UserRepoImpl() }.getOrNull()?.forgotPassword(email) { _, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )
                SettingsDivider()
                SettingsToggleRow(
                    icon = Icons.Outlined.VerifiedUser,
                    title = "Keep me signed in",
                    subtitle = "Remember session on app launch",
                    checked = rememberMe,
                    onCheckedChange = { enabled ->
                        rememberMe = enabled
                        authPrefs?.edit()?.apply {
                            putBoolean("remember_me", enabled)
                            if (enabled && !currentUser?.email.isNullOrBlank()) {
                                putString("saved_email", currentUser?.email)
                            } else if (!enabled) {
                                remove("saved_email")
                            }
                            apply()
                        }
                    }
                )
            }

            Spacer(Modifier.height(20.dp))

            SettingsSectionTitle("Explore & Map")
            SettingsCard {
                SettingsActionRow(
                    icon = Icons.Outlined.Map,
                    title = "Default map style",
                    subtitle = if (terrainMap) "Terrain (OSM-FR)" else "Standard (OpenStreetMap)",
                    onClick = { showMapStyleDialog = true }
                )
                SettingsDivider()
                SettingsActionRow(
                    icon = Icons.Outlined.Radar,
                    title = "Default search radius",
                    subtitle = defaultRadiusLabel,
                    onClick = { showRadiusDialog = true }
                )
                SettingsDivider()
                SettingsToggleRow(
                    icon = Icons.Outlined.NotificationsNone,
                    title = "Submission status updates",
                    subtitle = "Notify when a curator reviews your story",
                    checked = reviewAlerts,
                    onCheckedChange = { enabled ->
                        reviewAlerts = enabled
                        settingsPrefs?.edit()?.putBoolean("review_alerts", enabled)?.apply()
                    }
                )
            }

            Spacer(Modifier.height(20.dp))

            SettingsSectionTitle("App")
            SettingsCard {
                SettingsActionRow(
                    icon = Icons.Outlined.Info,
                    title = "About LocalLore",
                    subtitle = "Version 1.0 · Discover. Share. Preserve.",
                    onClick = { showAboutDialog = true }
                )
            }

            Spacer(Modifier.height(24.dp))

            OutlinedButton(
                onClick = { showDeleteDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, LL.Red),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LL.Red)
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    tint = LL.Red,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text("Delete account", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }

            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun SettingsSectionTitle(text: String) {
    Text(
        text = text,
        color = LL.Green,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.4.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = LL.Card),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(vertical = 4.dp)) {
            content()
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = LL.Green, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = LL.Ink, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = LL.Muted, fontSize = 13.sp)
        }
        Icon(
            painterResource(R.drawable.chevronright),
            contentDescription = null,
            tint = LL.Green,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = LL.Green, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = LL.Ink, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = LL.Muted, fontSize = 13.sp)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = LL.Green,
                uncheckedThumbColor = LL.Muted,
                uncheckedTrackColor = LL.GreenSoft
            )
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(color = LL.Divider, modifier = Modifier.padding(start = 58.dp, end = 18.dp))
}

@Composable
private fun EditProfileDialog(
    currentName: String,
    currentRole: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var selectedRole by remember { mutableStateOf(currentRole) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LL.Card,
        title = { Text("Edit profile", style = LL.heading(20)) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                Text("Role", color = LL.Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Reader", "Contributor").forEach { option ->
                        val isSelected = selectedRole == option
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedRole = option },
                            label = { Text(option) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LL.Green,
                                selectedLabelColor = Color.White,
                                containerColor = LL.Cream,
                                labelColor = LL.Ink
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, selectedRole) }) {
                Text("Save", color = LL.Green, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = LL.Muted)
            }
        }
    )
}

@Composable
private fun SingleChoiceDialog(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LL.Card,
        title = { Text(title, style = LL.heading(20)) },
        text = {
            Column {
                options.forEachIndexed { index, label ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(index) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = index == selectedIndex,
                            onClick = { onSelect(index) },
                            colors = RadioButtonDefaults.colors(selectedColor = LL.Green)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(label, color = LL.Ink, fontSize = 15.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = LL.Green)
            }
        }
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 820)
@Composable
private fun SettingsPreview() {
    LocalLOreTheme(dynamicColor = false) {
        SettingsScreen()
    }
}
