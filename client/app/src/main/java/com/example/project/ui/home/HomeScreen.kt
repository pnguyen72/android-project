package com.example.project.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.project.data.dao.QuizGroup
import com.example.project.data.repo.AppRepository

@Composable
fun HomeScreen(
    innerPadding: PaddingValues,
    repo: AppRepository,
    onQuizStart: (QuizGroup) -> Unit,
) {
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory(repo))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text("Quizzes", style = MaterialTheme.typography.headlineSmall)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            items(uiState.groups, key = QuizGroup::id) { group ->
                GroupCard(
                    group = group,
                    onStart = { onQuizStart(group) },
                    onReset = { viewModel.resetGroup(group) })
            }
        }
    }
}

@Composable
private fun GroupCard(group: QuizGroup, onStart: () -> Unit, onReset: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(group.name, style = MaterialTheme.typography.titleMedium)
                    if (group.masteredQuestions > 0) {
                        Text(
                            "Progress: ${group.masteredQuestions}/${group.totalQuestions}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                Text(group.description, style = MaterialTheme.typography.bodyMedium)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 48.dp, end = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = onStart,
                    enabled = group.remainingQuestions > 0,
                ) {
                    Text(if (group.remainingQuestions > 0) "Start" else "Completed")
                }
                if (group.masteredQuestions > 0) {
                    OutlinedButton(onClick = onReset) {
                        Text("Reset")
                    }
                }
            }
        }
    }
}
