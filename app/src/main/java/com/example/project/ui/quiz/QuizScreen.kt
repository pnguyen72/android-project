package com.example.project.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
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


@Composable
fun QuizScreen(
    innerPadding: PaddingValues,
    groupId: String,
    repo: AppRepository,
    onQuizComplete: () -> Unit,
) {
    val viewModel: QuizViewModel = viewModel(
        factory = QuizViewModel.Factory(
            repo = repo,
            groupId = groupId
        )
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
        val currentQuestion = uiState.currentQuestion
        if (uiState.isLoading || currentQuestion == null) {
            CircularProgressIndicator(modifier = Modifier.fillMaxWidth())
            return@Column
        }

        Text(text = "Swipe left for False, right for True")
        if (uiState.isAnswering) {
            Text(
                text = uiState.feedbackMessage ?: " ",
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            QuestionCard(
                questionId = currentQuestion.id,
                prompt = currentQuestion.prompt,
            ) {
                viewModel.submitAnswer(it)
            }
        }
    }
}
