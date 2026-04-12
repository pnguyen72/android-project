package com.example.project.ui.sync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.project.data.repo.SyncRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SyncUiState(val secret: String? = null) {
    val isEnabled get() = secret != null
}

class SyncViewModel(private val repo: SyncRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SyncUiState())
    val uiState: StateFlow<SyncUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.secretFlow().collect { secret ->
                _uiState.update { it.copy(secret = secret) }
            }
        }
    }

    fun enable(secret: String? = null) {
        viewModelScope.launch { repo.enableSync(secret) }
    }

    fun disable() {
        viewModelScope.launch { repo.disableSync() }
    }

    fun forcePush() {
        viewModelScope.launch { repo.forcePush() }
    }

    fun pull() {
        viewModelScope.launch { repo.pull() }
    }

    class Factory(private val repo: SyncRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SyncViewModel(repo = repo) as T
        }
    }
}
