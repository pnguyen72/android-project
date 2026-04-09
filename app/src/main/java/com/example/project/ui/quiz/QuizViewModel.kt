package com.example.project.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.project.data.local.entity.QuestionEntity
import com.example.project.data.local.AppRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUiState(
    val isLoading: Boolean = true,
    val currentQuestion: QuestionEntity? = null,
    val isSessionComplete: Boolean = false,
    val isAnswering: Boolean = false,
    val feedbackMessage: String? = null
)

class QuizViewModel( private val repo: AppRepository, private val groupId: String) : ViewModel() {
    private val startedAtEpochMs = System.currentTimeMillis()
    private var sessionEnded = false

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            loadNextQuestion()
        }
    }

    private suspend fun loadNextQuestion() {
        val nextQuestion = repo.getNextUnmasteredQuestion(groupId)
        _uiState.update {
            it.copy(
                isLoading = false,
                currentQuestion = nextQuestion,
                isSessionComplete = nextQuestion == null,
                isAnswering = false,
                feedbackMessage = null
            )
        }
    }

    fun submitAnswer(userAnswerTrue: Boolean) {
        val questionId = _uiState.value.currentQuestion?.id ?: return
        if (_uiState.value.isAnswering) return

        viewModelScope.launch {
            _uiState.update { it.copy(isAnswering = true) }

            val isCorrect = repo.submitAnswer(questionId, userAnswerTrue)
            _uiState.update {
                it.copy(feedbackMessage = if (isCorrect) "Correct" else "Incorrect")
            }

            delay(600)
            loadNextQuestion()
        }
    }

    fun finishSession() {
        if (sessionEnded) return
        sessionEnded = true

        viewModelScope.launch {
            repo.recordStudySession(
                groupId = groupId,
                startedAtEpochMs = startedAtEpochMs,
                endedAtEpochMs = System.currentTimeMillis()
            )
        }
    }

    class Factory(
        private val repo: AppRepository,
        private val groupId: String
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return QuizViewModel(repo = repo, groupId = groupId) as T
        }
    }
}