package com.example.project.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.project.data.local.GroupSummary
import com.example.project.data.local.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUIState(
    val isLoading: Boolean = true, val groups: List<GroupSummary> = emptyList()
)

class HomeViewModel(private val repo: AppRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUIState())
    val uiState: StateFlow<HomeUIState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.observeGroupSummaries().collect { groups ->
                _uiState.update {
                    it.copy(isLoading = false, groups = groups)
                }
            }
        }
    }

    fun resetGroup(groupId: String) {
        viewModelScope.launch {
            repo.resetGroupProgress(groupId)
        }
    }

    class Factory(private val repo: AppRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repo = repo) as T
        }
    }
}
