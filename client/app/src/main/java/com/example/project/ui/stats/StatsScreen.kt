package com.example.project.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.project.data.repo.LocalRepository
import com.example.project.ui.common.Swipeable
import com.example.project.ui.common.toDuration
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun StatsScreen(innerPadding: PaddingValues, repo: LocalRepository) {
    val viewModel: StatsViewModel = viewModel(factory = StatsViewModel.Factory(repo))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(36.dp)
    ) {
        Text("Statistics", style = MaterialTheme.typography.headlineSmall)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(36.dp)) {
            uiState.studyTime?.let {
                item {
                    Column {
                        StatTitle("Study time")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatItem(label = "Today", value = it.today.toDuration())
                            StatItem(label = "This week", value = it.thisWeek.toDuration())
                            StatItem(label = "This month", value = it.thisMonth.toDuration())
                        }
                    }
                }
            }

            uiState.streaks?.let {
                item {
                    Column {
                        StatTitle("Streaks")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatItem(label = "Current", value = "${it.current} days")
                            StatItem(label = "Longest", value = "${it.longest} days")
                        }
                    }
                }
            }

            uiState.heatmap?.let {
                item {
                    StatTitle("Heatmap")
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        MonthTitle(it.month)
                        Swipeable(
                            key = it.month,
                            modifier = Modifier.fillMaxWidth(),
                            canSwipeRight = it.hasPrevMonth,
                            canSwipeLeft = it.hasNextMonth,
                            onSwipeRight = viewModel.heatmap::toPrevMonth,
                            onSwipeLeft = viewModel.heatmap::toNextMonth,
                        ) { Heatmap(it.data) }
                    }

                }
            }

            uiState.pieChart?.let {
                item {
                    StatTitle("Study time by group")
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        MonthTitle(it.month)
                        Swipeable(
                            key = it.month,
                            modifier = Modifier.fillMaxWidth(),
                            canSwipeRight = it.hasPrevMonth,
                            canSwipeLeft = it.hasNextMonth,
                            onSwipeRight = viewModel.pieChart::toPrevMonth,
                            onSwipeLeft = viewModel.pieChart::toNextMonth,
                        ) { PieChart(it.data) }
                    }

                }
            }
        }
    }
}

@Composable
fun StatTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(bottom = 12.dp)

    )
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}


@Composable
fun MonthTitle(yearMonth: YearMonth) {
    val monthName = yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
    Text(
        "$monthName ${yearMonth.year} (swipe to change)",
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
