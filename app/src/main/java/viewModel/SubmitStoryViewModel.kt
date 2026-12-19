package viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import repo.FirebaseStoryRepository
import repo.StoryRepository

data class SubmitStoryUiState(
    val title: String = "",
    val selectedCategoryIndex: Int = 0,
    val body: String = "",
    val categories: List<String> = listOf("Memories", "Places", "Festivals", "Traditions"),
    val isSubmitting: Boolean = false,
    val isSubmitted: Boolean = false,
    val errorMessage: String? = null
)

class SubmitStoryViewModel(
    private val repository: StoryRepository = FirebaseStoryRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubmitStoryUiState())
    val uiState: StateFlow<SubmitStoryUiState> = _uiState.asStateFlow()

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(title = title, errorMessage = null) }
    }

    fun onCategorySelected(index: Int) {
        _uiState.update { it.copy(selectedCategoryIndex = index) }
    }

    fun onBodyChange(body: String) {
        _uiState.update { it.copy(body = body, errorMessage = null) }
    }

    fun submitStory() {
        val current = _uiState.value
        if (current.title.isBlank() || current.body.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter both a story title and your story.") }
            return
        }

        val category = current.categories.getOrElse(current.selectedCategoryIndex) { "Memories" }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.submitStory(
                title = current.title,
                category = category,
                body = current.body
            ).onSuccess {
                _uiState.update { it.copy(isSubmitting = false, isSubmitted = true) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = error.localizedMessage ?: "Failed to submit story."
                    )
                }
            }
        }
    }
}
