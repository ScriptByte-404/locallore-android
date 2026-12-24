package com.example.locallore.view

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Reviews
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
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
import com.example.locallore.view.theme.ForestGreen
import com.example.locallore.view.theme.WarmBeige
import com.example.locallore.viewmodel.UserViewModel

class AdminUserDetailsActivity : ComponentActivity(){
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AdminUserDetailsScreen()
        }
    }
}

@Composable
fun AdminUserDetailsScreen() {
    data class BottomNavItem(val label: String, val icon: ImageVector)

    val bottomNavItems = listOf(
        BottomNavItem("Home", Icons.Default.Home),
        BottomNavItem("Search Users", Icons.Default.Search),
        BottomNavItem("Review", Icons.Default.Reviews),
        BottomNavItem("Profile", Icons.Default.Person)
    )

    var selectedIndex by remember { mutableIntStateOf(0) }
    val isPreview = LocalInspectionMode.current
    val searchingUser by remember { mutableStateOf("") }
    val context = LocalContext.current

    val viewmodel = if (!isPreview) remember { UserViewModel(UserRepoImpl()) } else null

    if (!isPreview && viewmodel != null) {
        LaunchedEffect(Unit) {
            viewmodel.getAllUser()
        }
    }

    val usersState = if (!isPreview && viewmodel != null) {
        viewmodel.allUsers.observeAsState(initial = emptyList())
    } else null

    val userList = if (isPreview) {
        listOf(
            UserModel(id = "1", fullName = "John Doe", email = "john@example.com", role = "Reader"),
            UserModel(id = "2", fullName = "Jane Smith", email = "jane@example.com", role = "Contributor")
        )
    } else {
        usersState?.value.orEmpty()
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = WarmBeige
            ) {
                bottomNavItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = selectedIndex == index,
                        onClick = { selectedIndex = index },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ForestGreen,
                            selectedTextColor = ForestGreen,
                            indicatorColor = ForestGreen.copy(alpha = 0.15f),
                            unselectedIconColor = Color.Black,
                            unselectedTextColor = Color.Black
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(color = WarmBeige)
        ) {
            item {
                Text(
                    "User Details",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )

                OutlinedTextField(
                    value = searchingUser,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White,
                        unfocusedBorderColor = ForestGreen.copy(alpha = 0.1f),
                        focusedBorderColor = ForestGreen.copy(alpha = 0.1f)
                    ),
                    placeholder = { Text("Search places, stories, traditions ...") },
                    onValueChange = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.baseline_search_24),
                            contentDescription = "Search"
                        )
                    }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = { /*TODO*/ },
                        border = BorderStroke(1.dp, ForestGreen)
                    ) {
                        Text(
                            "All",
                            color = ForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    TextButton(
                        onClick = { /*TODO*/ },
                        border = BorderStroke(1.dp, ForestGreen)
                    ) {
                        Text(
                            "Reader",
                            color = ForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    TextButton(
                        onClick = { /*TODO*/ },
                        border = BorderStroke(1.dp, ForestGreen)
                    ) {
                        Text(
                            "Contributor",
                            color = ForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (userList.isEmpty()) {
                item {
                    Text(
                        "No users found in database",
                        modifier = Modifier.padding(16.dp),
                        color = Color.Gray
                    )
                }
            } else {
                items(userList.size) { i ->
                    val user = userList[i]
                    Card(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Image(
                                painter = painterResource(id = R.drawable.cover2),
                                contentDescription = null,
                                modifier = Modifier.size(50.dp)
                            )

                            Column(
                                modifier = Modifier.weight(4f)
                            ) {
                                Text(
                                    user.fullName,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(user.email, color = Color.Gray)
                                Text(user.role)
                            }

                            IconButton(
                                onClick = {
                                    if (viewmodel != null && user.id.isNotEmpty()) {
                                        viewmodel.deleteUser(user.id) { _, msg ->
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete User",
                                    tint = Color.Red
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminUserDetailsPreview() {
    AdminUserDetailsScreen()
}