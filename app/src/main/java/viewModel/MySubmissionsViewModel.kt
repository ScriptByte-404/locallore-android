package viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import model.StorySubmission
import model.SubmissionStatus
import repo.FirebaseStoryRepository
import repo.StoryRepository

data class MySubmissionsUiState(
    val submissions: List<StorySubmission> = emptyList(),
    val selectedFilterIndex: Int = 0,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val filteredSubmissions: List<StorySubmission>
        get() = when (selectedFilterIndex) {
            1 -> submissions.filter { it.statusEnum() == SubmissionStatus.PENDING }
            2 -> submissions.filter { it.statusEnum() == SubmissionStatus.APPROVED }
            3 -> submissions.filter { it.statusEnum() == SubmissionStatus.REJECTED }
            else -> submissions
        }
}

class MySubmissionsViewModel(
    private val repository: StoryRepository = FirebaseStoryRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MySubmissionsUiState())
    val uiState: StateFlow<MySubmissionsUiState> = _uiState.asStateFlow()

    init {
        observeSubmissions()
    }

    fun onFilterSelected(index: Int) {
        _uiState.update { it.copy(selectedFilterIndex = index) }
    }

    private fun observeSubmissions() {
        viewModelScope.launch {
            repository.observeSubmissions()
                .catch { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Unable to load submissions."
                        )
                    }
                }
                .collect { items ->
                    _uiState.update {
                        it.copy(
                            submissions = items,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
        }
    }
}
