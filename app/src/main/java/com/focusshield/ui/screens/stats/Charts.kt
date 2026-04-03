package com.focusshield.ui.screens.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

data class ChartData(
    val label: String,
    val value: Float,
    val color: Color
)

@Composable
fun SimpleBarChart(
    data: List<ChartData>,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) return
    
    val maxValue = data.maxOfOrNull { it.value } ?: return
    
    Canvas(modifier = modifier) {
        val barWidth = size.width / data.size
        val availableHeight = size.height
        
        data.forEachIndexed { index, item ->
            val barHeight = (item.value / maxValue) * availableHeight
            val x = index * barWidth + barWidth * 0.1f
            val actualBarWidth = barWidth * 0.8f
            
            drawRect(
                color = item.color,
                topLeft = Offset(x, availableHeight - barHeight),
                size = Size(actualBarWidth, barHeight)
            )
        }
    }
}

@Composable
fun SimplePieChart(
    data: List<ChartData>,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) return
    
    val total = data.sumOf { it.value.toDouble() }.toFloat()
    if (total == 0f) return
    
    Canvas(modifier = modifier) {
        var startAngle = -90f
        
        data.forEach { item ->
            val sweepAngle = (item.value / total) * 360f
            drawArc(
                color = item.color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true,
                size = Size(size.width, size.height)
            )
            startAngle += sweepAngle
        }
    }
}

@Composable
fun StatProgressBar(
    label: String,
    value: Float,
    maxValue: Float,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val progress = if (maxValue > 0) (value / maxValue).coerceIn(0f, 1f) else 0f
    
    Column(modifier = modifier) {
        androidx.compose.material3.Text(
            text = label,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.height(4.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        ) {
            // Background
            drawRect(
                color = Color.LightGray.copy(alpha = 0.3f),
                size = Size(size.width, size.height)
            )
            // Progress
            drawRect(
                color = color,
                size = Size(size.width * progress, size.height)
            )
        }
    }
}