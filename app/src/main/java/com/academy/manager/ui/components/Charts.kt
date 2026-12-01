package com.academy.manager.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** A simple, dependency-free line chart drawn on a Canvas. Good enough for the Reports
 *  screen's "collections over time" view without pulling in an external charting library. */
@Composable
fun SimpleLineChart(
    points: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary
) {
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .padding(horizontal = 4.dp, vertical = 8.dp)
        ) {
            if (points.isEmpty()) return@Canvas
            val maxVal = (points.maxOrNull() ?: 1f).coerceAtLeast(1f)
            val stepX = size.width / (points.size - 1).coerceAtLeast(1)
            val path = androidx.compose.ui.graphics.Path()
            points.forEachIndexed { index, value ->
                val x = stepX * index
                val y = size.height - (value / maxVal) * size.height
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, color = lineColor, style = Stroke(width = 5f))
            points.forEachIndexed { index, value ->
                val x = stepX * index
                val y = size.height - (value / maxVal) * size.height
                drawCircle(color = lineColor, radius = 5f, center = Offset(x, y))
            }
        }
        if (labels.size >= 2) {
            androidx.compose.foundation.layout.Row(modifier = Modifier.fillMaxWidth()) {
                Text(labels.first(), style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                Text(
                    labels.last(),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
            }
        }
    }
}

/** A simple, dependency-free horizontal bar chart drawn on Canvas, used for "outstanding by
 *  batch" and similar categorical breakdowns. */
@Composable
fun SimpleBarChart(
    entries: List<Pair<String, Float>>,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.secondary,
    valueFormatter: (Float) -> String = { it.toInt().toString() }
) {
    val maxVal = (entries.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)
    Column(modifier = modifier) {
        entries.forEach { (label, value) ->
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                androidx.compose.foundation.layout.Row(modifier = Modifier.fillMaxWidth()) {
                    Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Text(valueFormatter(value), style = MaterialTheme.typography.bodyMedium)
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .padding(top = 4.dp)
                ) {
                    val fraction = (value / maxVal).coerceIn(0f, 1f)
                    drawRect(
                        color = barColor.copy(alpha = 0.18f),
                        size = size
                    )
                    drawRect(
                        color = barColor,
                        size = androidx.compose.ui.geometry.Size(width = size.width * fraction, height = size.height)
                    )
                }
            }
        }
    }
}
