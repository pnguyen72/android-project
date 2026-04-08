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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.project.data.repository.GroupSummary

@Composable
fun HomeScreen(
    innerPadding: PaddingValues,
    uiState: HomeUIState,
    onStartGroup: (String, String) -> Unit,
    onResetGroup: (String) -> Unit
) {
    if (uiState.isLoading) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Quiz groups", style = MaterialTheme.typography.headlineSmall
            )
        }

        items(uiState.groups, key = GroupSummary::id) { group ->
            GroupCard(
                group = group,
                onStartGroup = { onStartGroup(group.id, group.name) },
                onResetGroup = { onResetGroup(group.id) })
        }
    }
}

@Composable
private fun GroupCard(
    group: GroupSummary, onStartGroup: () -> Unit, onResetGroup: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = group.name, style = MaterialTheme.typography.titleLarge)
            Text(text = group.description, style = MaterialTheme.typography.bodyMedium)

            if (group.masteredQuestions > 0) {
                Text(
                    text = "Progress: ${group.masteredQuestions}/${group.totalQuestions}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = onStartGroup,
                modifier = Modifier.fillMaxWidth(),
                enabled = group.remainingQuestions > 0
            ) {
                Text(text = if (group.remainingQuestions > 0) "Start group" else "Completed")
            }

            if (group.masteredQuestions > 0) {
                OutlinedButton(onClick = onResetGroup, modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Reset progress for this group")
                }
            }
        }
    }
}
