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
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun StatsScreen(innerPadding: PaddingValues, repo: LocalRepository) {
    val viewModel: StatsViewModel = viewModel(
        factory = StatsViewModel.Factory(repo)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(36.dp)
    ) {
        item {
            Text(
                text = "Statistics",
                style = MaterialTheme.typography.headlineSmall,
            )
        }

        uiState.studyTime?.let {
            item {
                Column {
                    StatTitle("Study time")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatItem(label = "Today", value = it.today.toHumanTime())
                        StatItem(label = "This week", value = it.thisWeek.toHumanTime())
                        StatItem(label = "This month", value = it.thisMonth.toHumanTime())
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
                Column {
                    StatTitle("Heatmap")
                    Swipeable(
                        key = it.month,
                        modifier = Modifier.fillMaxWidth(),
                        canSwipeRight = it.hasPrevMonth,
                        canSwipeLeft = it.hasNextMonth,
                        onSwipeRight = viewModel.heatmap::toPrevMonth,
                        onSwipeLeft = viewModel.heatmap::toNextMonth,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            MonthTitle(it.month)
                            Heatmap(it.data)
                        }
                    }
                }
            }
        }

        uiState.pieChart?.let {
            item {
                Column {
                    StatTitle("Study time by group")
                    Swipeable(
                        key = it.month,
                        modifier = Modifier.fillMaxWidth(),
                        canSwipeRight = it.hasPrevMonth,
                        canSwipeLeft = it.hasNextMonth,
                        onSwipeRight = viewModel.pieChart::toPrevMonth,
                        onSwipeLeft = viewModel.pieChart::toNextMonth,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            MonthTitle(it.month)
                            PieChart(it.data)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(bottom = 12.dp)

    )
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodySmall)
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}


@Composable
fun MonthTitle(yearMonth: YearMonth) {
    val monthName = yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
    Text(
        text = "$monthName ${yearMonth.year} (swipe to change)",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
