package com.example.project.ui.sync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.project.data.repo.SyncRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class ServerStatus(val lastSyncEpoch: Long?)

data class SyncUiState(
    val inputSecret: String = "",
    val secret: String? = null,
    val isSecretLoaded: Boolean = false,
    val isToggling: Boolean = false,
    val serverStatus: ServerStatus? = null,
) {
    val isSyncEnabled get() = secret != null
}

class SyncViewModel(private val repo: SyncRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SyncUiState())
    val uiState: StateFlow<SyncUiState> = _uiState.asStateFlow()

    private val _errorEvents = Channel<String>()
    val errorEvents = _errorEvents.receiveAsFlow()

    private val _secretEvents = Channel<String>()
    val secretEvents = _secretEvents.receiveAsFlow()

    init {
        viewModelScope.launch {
            repo.secretFlow().collect { secret ->
                _uiState.update {
                    it.copy(secret = secret, isSecretLoaded = true)
                }
                if (secret != null) {
                    refreshSyncStatus()
                }
            }
        }
    }

    suspend fun refreshSyncStatus() {
        val result = repo.syncStatus()
        if (result.isSuccess) {
            _uiState.update {
                it.copy(
                    serverStatus = ServerStatus(lastSyncEpoch = result.getOrNull())
                )
            }
        } else {
            _uiState.update { it.copy(serverStatus = null) }
        }
    }

    fun updateInputSecret(value: String) {
        _uiState.update { it.copy(inputSecret = value) }
    }

    fun setSyncEnabled(enable: Boolean) {
        if (_uiState.value.isToggling || !_uiState.value.isSecretLoaded) return

        viewModelScope.launch {
            _uiState.update { it.copy(isToggling = true) }

            if (enable) {
                val resultSecret = repo.enable(uiState.value.inputSecret).getOrNull()
                if (resultSecret != null) {
                    _secretEvents.send(resultSecret)
                } else {
                    _errorEvents.send("Failed to enable sync")
                }
            } else {
                repo.disable()
                _uiState.update { it.copy(inputSecret = "") }
            }

            _uiState.update { it.copy(isToggling = false) }
        }
    }

    fun forcePush() {
        viewModelScope.launch {
            val result = repo.forcePush()
            if (result.isSuccess) {
                refreshSyncStatus()
            } else {
                _errorEvents.send("Push failed")
            }
        }
    }

    fun pull() {
        viewModelScope.launch {
            val result = repo.pull()
            if (result.isSuccess) {
                refreshSyncStatus()
            } else {
                _errorEvents.send("Pull failed")
            }
        }
    }

    class Factory(private val repo: SyncRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SyncViewModel(repo) as T
        }
    }
}
