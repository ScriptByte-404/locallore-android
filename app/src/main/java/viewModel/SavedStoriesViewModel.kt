package viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import model.SavedStoryItem
import repo.FirebaseStoryRepository
import repo.StoryRepository

data class SavedStoriesUiState(
    val stories: List<SavedStoryItem> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class SavedStoriesViewModel(
    private val repository: StoryRepository = FirebaseStoryRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavedStoriesUiState())
    val uiState: StateFlow<SavedStoriesUiState> = _uiState.asStateFlow()

    init {
        observeSavedStories()
    }

    fun saveStory(story: SavedStoryItem) {
        viewModelScope.launch {
            repository.saveStory(story)
        }
    }

    fun removeStory(storyId: String) {
        viewModelScope.launch {
            repository.removeSavedStory(storyId)
        }
    }

    private fun observeSavedStories() {
        viewModelScope.launch {
            repository.observeSavedStories()
                .catch { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Unable to load saved stories."
                        )
                    }
                }
                .collect { items ->
                    _uiState.update {
                        it.copy(
                            stories = items,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
        }
    }
}
