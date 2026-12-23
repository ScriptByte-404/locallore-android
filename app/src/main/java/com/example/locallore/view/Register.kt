package com.example.locallore.view

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locallore.R
import com.example.locallore.model.UserModel
import com.example.locallore.repo.UserRepo
import com.example.locallore.repo.UserRepoImpl
import com.example.locallore.view.theme.LocalLOreTheme
import com.example.locallore.viewmodel.UserViewModel

private val DarkGreenPrimary = Color(0xFF1B4D3E)
private val LightCreamBackground = Color(0xFFF8F5EE)
private val InputBorderColor = Color(0xFFEDE8DE)
private val SubtitleGray = Color(0xFF6E7874)
private val DarkTitleColor = Color(0xFF0D1C17)
private val SelectedCardBackground = Color(0xFFEFECE6)
private val SelectedCardBorder = Color(0xFF1B4D3E)

class RegistrationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LocalLOreTheme {
                RegisterScreen(
                    onLoginClick = {
                        finish()
                    }
                )
            }
        }
    }
}
@Composable
fun RegisterScreen(
    onLoginClick: () -> Unit = {},
    userViewModel: UserViewModel = remember {
        try {
            UserViewModel(UserRepoImpl())
        } catch (_: Exception) {
            UserViewModel(object : UserRepo {
                override fun login(email: String, password: String, role: String, callback: (Boolean, String) -> Unit) {}
                override fun register(fullName: String, email: String, password: String, role: String, callback: (Boolean, String, String) -> Unit) {}
                override fun addUserToDatabase(id: String, model: UserModel, callback: (Boolean, String) -> Unit) {}
                override fun editProfile(userId: String, model: UserModel, callback: (Boolean, String) -> Unit) {}
                override fun deleteProfile(userId: String, callback: (Boolean, String) -> Unit) {}
                override fun getUserById(id: String, callback: (Boolean, String, UserModel?) -> Unit) {}
                override fun getAllUsers(callback: (Boolean, String, List<UserModel>?) -> Unit) {}
                override fun logout(callback: (Boolean, String) -> Unit) {}
                override fun forgotPassword(email: String, callback: (Boolean, String) -> Unit) {}
            })
        }
    }
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("Contributor") }
    val context = LocalContext.current

    val activity = context as? Activity

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DarkGreenPrimary
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .background(DarkGreenPrimary)
        ) {
            // Header with Background Image & App Branding
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bg_historic_building),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Branding Content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                // Logo Icon & App Title Row
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = "LocalLore Logo",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = "LocalLore",
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Discover. Share. Preserve.",
                    color = Color.White.copy(alpha = 0.95f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 0.3.sp
                )
            }
        }

        // Main White Content Sheet Container
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 230.dp)
                .fillMaxSize(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.Start
            ) {
                // Title
                Text(
                    text = "Create your account",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = DarkTitleColor
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Subtitle
                Text(
                    text = "Join neighbours sharing the stories\nthat make a place.",
                    fontSize = 14.sp,
                    color = SubtitleGray,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Full Name Field Label
                Text(
                    text = "Full name",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTitleColor
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Full Name Input Field
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Enter your full name",
                            color = SubtitleGray,
                            fontSize = 14.sp
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = "Full Name Icon",
                            tint = DarkGreenPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = DarkGreenPrimary,
                        unfocusedTextColor = DarkGreenPrimary,
                        focusedContainerColor = LightCreamBackground,
                        unfocusedContainerColor = LightCreamBackground,
                        disabledContainerColor = LightCreamBackground,
                        focusedBorderColor = InputBorderColor,
                        unfocusedBorderColor = InputBorderColor
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Email Field Label
                Text(
                    text = "Email",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTitleColor
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Email Input Field
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Enter your email",
                            color = SubtitleGray,
                            fontSize = 14.sp
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = "Email Icon",
                            tint = DarkGreenPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = DarkGreenPrimary,
                        unfocusedTextColor = DarkGreenPrimary,
                        focusedContainerColor = LightCreamBackground,
                        unfocusedContainerColor = LightCreamBackground,
                        disabledContainerColor = LightCreamBackground,
                        focusedBorderColor = InputBorderColor,
                        unfocusedBorderColor = InputBorderColor
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Password Field Label
                Text(
                    text = "Password",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTitleColor
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Password Input Field
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "At least 8 characters",
                            color = SubtitleGray,
                            fontSize = 14.sp
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = "Password Icon",
                            tint = DarkGreenPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = DarkGreenPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = DarkGreenPrimary,
                        unfocusedTextColor = DarkGreenPrimary,
                        focusedContainerColor = LightCreamBackground,
                        unfocusedContainerColor = LightCreamBackground,
                        disabledContainerColor = LightCreamBackground,
                        focusedBorderColor = InputBorderColor,
                        unfocusedBorderColor = InputBorderColor
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Choose your role label
                Text(
                    text = "Choose your role",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTitleColor
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Role Selector Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RoleCard(
                        modifier = Modifier.weight(1f),
                        title = "Reader",
                        subtitle = "Explore & save stories",
                        icon = Icons.Outlined.AutoStories,
                        isSelected = selectedRole == "Reader",
                        onClick = { selectedRole = "Reader" }
                    )

                    RoleCard(
                        modifier = Modifier.weight(1f),
                        title = "Contributor",
                        subtitle = "Share & preserve lore",
                        icon = Icons.Outlined.Create,
                        isSelected = selectedRole == "Contributor",
                        onClick = { selectedRole = "Contributor" }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Create Account Button
                Button(
                    onClick = {
                        val trimmedName = fullName.trim()
                        val trimmedEmail = email.trim()
                        if (trimmedName.isEmpty() || trimmedEmail.isEmpty() || password.isEmpty()) {
                            Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (password.length < 8) {
                            Toast.makeText(context, "Password must be at least 8 characters", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        userViewModel.register(trimmedName, trimmedEmail, password, selectedRole) { success, message, userId ->
                            if (success) {
                                val model = UserModel(
                                    fullName = trimmedName,
                                    id = userId,
                                    email = trimmedEmail,
                                    role = selectedRole
                                )
                                userViewModel.addUserToDatabase(userId, model) { dbSuccess, dbMessage ->
                                    if (dbSuccess) {
                                        Toast.makeText(context, "Account created! Please log in.", Toast.LENGTH_SHORT).show()
                                        activity?.finish()
                                    } else {
                                        Toast.makeText(context, dbMessage, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            } else {
                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkGreenPrimary
                    )
                ) {
                    Text(
                        text = "Create account",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Footer: Already have an account? Log in
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Already have an account?",
                        color = SubtitleGray,
                        fontSize = 14.sp
                    )
                    TextButton(onClick = onLoginClick) {
                        Text(
                            text = "Log in",
                            color = DarkGreenPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
}

@Composable
private fun RoleCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) SelectedCardBackground else Color.White
    val borderColor = if (isSelected) SelectedCardBorder else InputBorderColor
    val borderWidth = if (isSelected) 1.5.dp else 1.dp

    Surface(
        modifier = modifier
            .height(110.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(width = borderWidth, color = borderColor, shape = RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = backgroundColor,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = DarkGreenPrimary,
                    modifier = Modifier.size(24.dp)
                )
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = DarkGreenPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTitleColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = SubtitleGray
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
fun RegisterScreenPreview() {
    LocalLOreTheme {
        RegisterScreen()
    }
}
