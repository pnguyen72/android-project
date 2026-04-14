package com.example.project.ui.quiz

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.project.data.repo.AppRepository
import com.example.project.ui.common.Swipeable


@Composable
fun QuizScreen(
    innerPadding: PaddingValues,
    groupId: String,
    groupName: String,
    repo: AppRepository,
    onQuizEnd: () -> Unit,
) {
    val viewModel: QuizViewModel = viewModel(factory = QuizViewModel.Factory(repo, groupId))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isSessionComplete) {
        LaunchedEffect(Unit) {
            onQuizEnd()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(16.dp)
    ) {
        Text(groupName, style = MaterialTheme.typography.headlineSmall)

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val currentQuestion = uiState.currentQuestion ?: return@Column

            if (uiState.isCorrect != null) {
                FeedbackCard(uiState.isCorrect == true)
            } else if (!uiState.isAnswered) {
                Text(
                    "Swipe left for False, right for True",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                QuestionCard(
                    questionId = currentQuestion.id,
                    prompt = currentQuestion.prompt,
                    onAnswer = viewModel::submitAnswer
                )
            }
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
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.7f),
        onSwipeRight = { onAnswer(true) },
        onSwipeLeft = { onAnswer(false) },
    ) {
        Card(
            modifier = Modifier.fillMaxSize(),
            colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    prompt,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}


private fun Boolean.getColor(isDark: Boolean) = if (this) {
    if (isDark) Color(0xFF1B5E20) else Color(0xFF4CAF50)
} else {
    if (isDark) Color(0xFFB71C1C) else Color(0xFFF44336)
}

@Composable
fun FeedbackCard(isCorrect: Boolean) {
    val isDark = isSystemInDarkTheme()
    Card(
        modifier = Modifier
            .width(200.dp)
            .height(100.dp),
        colors = CardDefaults.cardColors(isCorrect.getColor(isDark)),
        shape = RoundedCornerShape(16.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                if (isCorrect) "Correct" else "Incorrect",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}
