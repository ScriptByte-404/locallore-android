package com.example.locallore.ui.admin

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
import com.example.locallore.ui.components.LL
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** UI state for Admin Profile screen. */
data class AdminProfileUiState(
    val isLoading: Boolean = true,
    val adminProfile: UserProfile? = null,
    val error: String? = null
)

/** ViewModel managing backend integration for Admin Profile screen. */
class AdminProfileViewModel(
    private val repository: ProfileRepository = FakeProfileRepository(),
    private val adminId: String = "admin_1"
) : ViewModel() {

    private val _state = MutableStateFlow(AdminProfileUiState())
    val state: StateFlow<AdminProfileUiState> = _state.asStateFlow()

    init {
        loadAdminProfile()
    }

    fun loadAdminProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val profile = repository.getAdminProfile(adminId)
                if (profile != null && profile.isAdmin) {
                    _state.update { it.copy(isLoading = false, adminProfile = profile) }
                } else {
                    _state.update { it.copy(isLoading = false, error = "Admin profile not found") }
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Failed to load admin profile") }
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit = {}) {
        viewModelScope.launch {
            onLoggedOut()
        }
    }
}

/** Connects AdminProfileViewModel to AdminProfileScreen with state management. */
@Composable
fun AdminProfileRoute(
    viewModel: AdminProfileViewModel = viewModel(),
    onBack: () -> Unit = {},
    onReviewQueue: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()

    when {
        state.isLoading -> {
            Scaffold(containerColor = LL.Cream) { padding ->
                Box(
                    modifier = Modifier.padding(padding).fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = LL.Green)
                }
            }
        }
        state.error != null -> {
            Scaffold(containerColor = LL.Cream) { padding ->
                Box(
                    modifier = Modifier.padding(padding).fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(state.error ?: "Error loading admin profile", color = LL.Red, fontSize = 16.sp)
                }
            }
        }
        state.adminProfile != null -> {
            val admin = state.adminProfile!!
            AdminProfileScreen(
                name = admin.name,
                role = admin.role,
                avatarRes = admin.avatarRes,
                onBack = onBack,
                onReviewQueue = onReviewQueue,
                onLogout = { viewModel.logout(onLogout) }
            )
        }
    }
}