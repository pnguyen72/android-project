package com.example.project.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.project.data.local.AppRepository
import com.example.project.data.local.entity.QuestionEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUiState(
    val currentQuestion: QuestionEntity? = null,
    val isSessionComplete: Boolean = false,
    val isAnswered: Boolean = false,
    val isCorrect: Boolean? = null,
)

class QuizViewModel(private val repo: AppRepository, private val groupId: String) : ViewModel() {
    private val startEpoch = System.currentTimeMillis() / 1000

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { loadNextQuestion() }
    }

    private suspend fun loadNextQuestion() {
        val nextQuestion = repo.getNextUnmasteredQuestion(groupId)
        _uiState.update {
            it.copy(
                currentQuestion = nextQuestion,
                isSessionComplete = nextQuestion == null,
                isAnswered = false,
                isCorrect = null
            )
        }
    }

    fun submitAnswer(userAnswerTrue: Boolean) {
        val questionId = _uiState.value.currentQuestion?.id ?: return
        if (_uiState.value.isAnswered) return

        viewModelScope.launch {
            _uiState.update { it.copy(isAnswered = true) }

            val isCorrect = repo.submitAnswer(questionId, userAnswerTrue)
            _uiState.update { it.copy(isCorrect = isCorrect) }

            delay(1000)
            loadNextQuestion()
        }
    }

    fun finishSession() {
        viewModelScope.launch {
            repo.recordStudySession(
                groupId = groupId,
                startEpoch = startEpoch,
                endEpoch = System.currentTimeMillis() / 1000
            )
        }
    }

    class Factory(
        private val repo: AppRepository, private val groupId: String
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return QuizViewModel(repo = repo, groupId = groupId) as T
        }
    }
}