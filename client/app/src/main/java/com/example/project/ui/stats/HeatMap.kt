package com.example.project.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun Heatmap(heatLevels: List<HeatLevel?>) {
    val isDark = isSystemInDarkTheme()
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (row in 0 until 6) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
            ) {
                for (col in 0 until 7) {
                    Box(
                        Modifier
                            .weight(1f, fill = false)
                            .width(24.dp)
                            .aspectRatio(1f)
                            .background(
                                color = heatLevels[row * 7 + col].getColor(isDark),
                                shape = RoundedCornerShape(4.dp)
                            )
                    )
                }
            }
        }

    }
}


private fun HeatLevel?.getColor(isDark: Boolean) = if (this == null) Color.Transparent
else when (this) {
    HeatLevel.NONE -> if (isDark) Color(0xFF333333) else Color(0xFFDDDDDD)
    HeatLevel.LOW -> if (isDark) Color(0xFF1B5E20) else Color(0xFFA5D6A7)
    HeatLevel.HIGH -> if (isDark) Color(0xFF4CAF50) else Color(0xFF388E3C)
}