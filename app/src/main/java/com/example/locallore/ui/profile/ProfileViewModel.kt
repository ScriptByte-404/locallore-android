package com.example.locallore.ui.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.locallore.model.FakeProfileRepository
import com.example.locallore.model.ProfileRepository
import com.example.locallore.model.UserProfile
import com.example.locallore.ui.components.BottomTab
import com.example.locallore.ui.components.LL
import com.example.locallore.ui.components.LocalLoreBottomBar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Current state for User Profile screen. */
data class ProfileUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile? = null,
    val error: String? = null
)

/** ViewModel handling backend data and logic for User Profile screen. */
class ProfileViewModel(
    private val repository: ProfileRepository = FakeProfileRepository(),
    private val currentUserId: String = "user_1"
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val userProfile = repository.getProfile(currentUserId)
                if (userProfile != null) {
                    _state.update { it.copy(isLoading = false, profile = userProfile) }
                } else {
                    _state.update { it.copy(isLoading = false, error = "Profile not found") }
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Failed to load profile") }
            }
        }
    }

    fun refreshStats() {
        repository.observeProfileStats(currentUserId) { success, _, stats ->
            if (success && stats != null) {
                _state.update { current ->
                    current.profile?.let { p ->
                        current.copy(profile = p.copy(stats = stats))
                    } ?: current
                }
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit = {}) {
        viewModelScope.launch {
            onLoggedOut()
        }
    }
}

/** Connects ProfileViewModel to ProfileScreen with state handling and loading states. */
@Composable
fun ProfileRoute(
    viewModel: ProfileViewModel = viewModel(),
    onMySubmissions: () -> Unit = {},
    onSavedStories: () -> Unit = {},
    onSettings: () -> Unit = {},
    onLogout: () -> Unit = {},
    onTabSelected: (BottomTab) -> Unit = {}
) {
    val state by viewModel.state.collectAsState()

    when {
        state.isLoading -> {
            Scaffold(
                containerColor = LL.Cream,
                bottomBar = { LocalLoreBottomBar(BottomTab.Profile, onTabSelected) }
            ) { padding ->
                Box(
                    modifier = Modifier.padding(padding).fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = LL.Green)
                }
            }
        }
        state.error != null -> {
            Scaffold(
                containerColor = LL.Cream,
                bottomBar = { LocalLoreBottomBar(BottomTab.Profile, onTabSelected) }
            ) { padding ->
                Box(
                    modifier = Modifier.padding(padding).fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(state.error ?: "Error", color = LL.Red, fontSize = 16.sp)
                }
            }
        }
        state.profile != null -> {
            val p = state.profile!!
            ProfileScreen(
                name = p.name,
                role = p.role,
                submitted = p.stats.submittedCount,
                saved = p.stats.savedCount,
                comments = p.stats.commentsCount,
                avatarRes = p.avatarRes,
                onMySubmissions = onMySubmissions,
                onSavedStories = onSavedStories,
                onSettings = onSettings,
                onLogout = { viewModel.logout(onLogout) },
                onTabSelected = onTabSelected
            )
        }
    }
}