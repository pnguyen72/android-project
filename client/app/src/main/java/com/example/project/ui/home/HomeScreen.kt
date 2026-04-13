package com.example.project.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
    onStartGroup: (QuizGroup) -> Unit,
) {
    val viewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.Factory(repo)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()


    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Text(
                text = "Quizzes",
                style = MaterialTheme.typography.headlineSmall,
            )
        }

        items(uiState.groups, key = QuizGroup::id) { group ->
            GroupCard(
                group = group,
                onStart = { onStartGroup(group) },
                onReset = { viewModel.resetGroup(group) })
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
            Text(text = group.name, style = MaterialTheme.typography.titleMedium)
            Text(text = group.description, style = MaterialTheme.typography.bodyMedium)

            if (group.masteredQuestions > 0) {
                Text(
                    text = "Progress: ${group.masteredQuestions}/${group.totalQuestions}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Column() {
                Button(
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = group.remainingQuestions > 0
                ) {
                    Text(if (group.remainingQuestions > 0) "Start group" else "Completed")
                }
                if (group.masteredQuestions > 0) {
                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Reset progress")
                    }
                }
            }
        }
    }
}
