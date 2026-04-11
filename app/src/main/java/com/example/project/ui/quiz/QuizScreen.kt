package com.example.project.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.project.data.local.AppRepository
import com.example.project.ui.common.Swipeable


@Composable
fun QuizScreen(
    innerPadding: PaddingValues,
    groupId: String,
    repo: AppRepository,
    onQuizComplete: () -> Unit,
) {
    val viewModel: QuizViewModel = viewModel(
        factory = QuizViewModel.Factory(repo, groupId)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DisposableEffect(viewModel) {
        onDispose {
            viewModel.finishSession()
        }
    }

    if (uiState.isSessionComplete) {
        LaunchedEffect(Unit) {
            onQuizComplete()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val currentQuestion = uiState.currentQuestion ?: return@Column

        Text(text = "Swipe left for False, right for True")
        if (uiState.isCorrect != null) {
            Text(
                text = if (uiState.isCorrect == true) "Correct" else "Incorrect",
                modifier = Modifier.fillMaxWidth(),
            )
        } else if (!uiState.isAnswered) {
            QuestionCard(
                questionId = currentQuestion.id,
                prompt = currentQuestion.prompt,
                onAnswer = viewModel::submitAnswer
            )
        }
    }
}


@Composable
fun QuestionCard(
    questionId: String,
    prompt: String,
    onAnswer: (Boolean) -> Unit,
) {
    Swipeable(
        key = questionId,
        modifier = Modifier.fillMaxWidth(),
        onSwipeRight = { onAnswer(true) },
        onSwipeLeft = { onAnswer(false) },
    ) {
        Text(text = prompt, modifier = Modifier.fillMaxWidth())
    }
}
