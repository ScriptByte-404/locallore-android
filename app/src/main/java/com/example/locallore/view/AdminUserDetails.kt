package com.example.locallore.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locallore.R
import com.example.locallore.model.UserModel
import com.example.locallore.repo.UserRepoImpl
import com.example.locallore.view.theme.ForestGreen
import com.example.locallore.view.theme.WarmBeige
import com.example.locallore.viewmodel.UserViewModel

class AdminUserDetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AdminUserDetailsScreen() }
    }
}

@Composable
fun AdminUserDetailsScreen() {

    var selectedUser by remember { mutableStateOf<UserModel?>(null) }

    var userToDelete by remember { mutableStateOf<UserModel?>(null) }

    var selectedTab by remember { mutableIntStateOf(1) }
    val tabs = listOf(
        "Home" to Icons.Default.Home,
        "Users" to Icons.Default.Search,
        "Review" to Icons.Default.Reviews,
        "Profile" to Icons.Default.Person
    )

    val context = LocalContext.current
    val viewModel = remember { UserViewModel(UserRepoImpl()) }

    val loading by viewModel.loading.observeAsState(false)
    val allUsers by viewModel.allUsers.observeAsState()
    val users = allUsers.orEmpty()
    LaunchedEffect(Unit) { viewModel.getAllUser() }
    var roleFilter by remember { mutableStateOf("All") }

    var query by remember { mutableStateOf("") }
    val visibleUsers = users.filter {
        (roleFilter == "All" || it.role.equals(roleFilter, ignoreCase = true)) &&
                (it.fullName.contains(query.trim(), ignoreCase = true) ||
                        it.email.contains(query.trim(), ignoreCase = true))
    }

    Scaffold(
        containerColor = WarmBeige,
        bottomBar = {
            NavigationBar(containerColor = WarmBeige) {
                tabs.forEachIndexed { index, (label, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("User Details", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }

            item {
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    placeholder = { Text("Search by name or email") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Reader", "Contributor").forEach { role ->
                        FilterChip(
                            selected = roleFilter == role,
                            onClick = { roleFilter = role },
                            label = { Text(role) }
                        )
                    }
                }
            }

            if (loading) {
                item { CircularProgressIndicator(color = ForestGreen) }
            } else if (visibleUsers.isEmpty()) {
                item { Text("No users found", color = Color.Gray) }
            }

            items(visibleUsers)  { user ->
                UserCard(
                    user.fullName, user.email, user.role,
                    onDelete = { userToDelete = user },
                    onClick = { selectedUser = user }
                )
            }
        }
    }

    userToDelete?.let { user ->
        AlertDialog(
            onDismissRequest = { userToDelete = null },
            title = { Text("Delete user?") },
            text = { Text("This removes ${user.fullName}'s profile.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteUser(user.id) { _, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                    userToDelete = null
                }) { Text("Delete", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { userToDelete = null }) { Text("Cancel") }
            }
        )
    }

    selectedUser?.let { user ->
        AlertDialog(
            onDismissRequest = { selectedUser = null },
            title = { Text(user.fullName) },
            text = { Text("Email: ${user.email}\nRole: ${user.role}\nID: ${user.id}") },
            confirmButton = {
                TextButton(onClick = { selectedUser = null }) { Text("Close") }
            }
        )
    }

}

@Composable
fun UserCard(name: String, email: String, role: String, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(onClick = onClick, colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.cover2),
                contentDescription = null,
                modifier = Modifier.size(50.dp).clip(CircleShape)
            )
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(name, fontWeight = FontWeight.Bold)
                Text(email, color = Color.Gray)
                Text(role, color = ForestGreen)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Delete user", tint = Color.Red)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminUserDetailsPreview() {
    AdminUserDetailsScreen()
}