package com.example.project.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.project.data.local.AppDatabase
import com.example.project.data.repository.GroupSummary
import com.example.project.data.repository.QuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUIState(
    val isLoading: Boolean = true, val groups: List<GroupSummary> = emptyList()
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = QuizRepository(AppDatabase.getInstance(application))

    private val _uiState = MutableStateFlow(HomeUIState())
    val uiState: StateFlow<HomeUIState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeGroupSummaries().collect { groups ->
                _uiState.update {
                    it.copy(isLoading = false, groups = groups)
                }
            }
        }
    }

    fun resetGroup(groupId: String) {
        viewModelScope.launch {
            repository.resetGroupProgress(groupId)
        }
    }
}
