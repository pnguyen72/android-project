package com.example.project.ui.stats

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.project.data.local.dao.GroupStudyTime
import java.util.Locale

data class PieChartSlice(
    val label: String, val seconds: Long, val color: Color
)

private val colors = listOf(
    Color(0xFF1F77B4),
    Color(0xFFFF7F0E),
    Color(0xFF2CA02C),
    Color(0xFFD62728),
    Color(0xFF9467BD),
    Color(0xFF8C564B),
    Color(0xFFE377C2),
    Color(0xFF7F7F7F),
    Color(0xFFBCBD22),
    Color(0xFF17BECF),
)

@Composable
fun PieChart(groups: List<GroupStudyTime>) {
    val slices = groups.filter { it.time > 0L }.sortedByDescending { it.time }.take(colors.size)
        .mapIndexed { index, it ->
            PieChartSlice(
                label = it.groupName,
                seconds = it.time,
                color = colors[index],
            )
        }
    val totalSeconds = slices.sumOf { it.seconds }
    if (totalSeconds == 0L) return

    val chart = @Composable {
        Canvas(
            modifier = Modifier
                .width(240.dp)
                .aspectRatio(1f)
        ) {
            var startAngle = -90f
            slices.forEach {
                val sweepAngle = (it.seconds.toFloat() / totalSeconds.toFloat()) * 360f
                drawArc(
                    color = it.color,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = true,
                )
                startAngle += sweepAngle
            }
        }
    }

    val legend = @Composable { ->
        Column(
            modifier = Modifier.width(300.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            slices.forEach {
                val percentage = (it.seconds.toFloat() / totalSeconds.toFloat()) * 100f
                PieLegendRow(
                    label = it.label,
                    color = it.color,
                    value = "${it.seconds.toHumanTime()} (${
                        String.format(Locale.getDefault(), "%.1f", percentage)
                    }%)",
                )
            }
        }
    }

    if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(36.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            chart()
            legend()
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            chart()
            legend()
        }
    }
}

@Composable
private fun PieLegendRow(label: String, color: Color, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Spacer(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )

        Text(
            text = label,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium,
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
