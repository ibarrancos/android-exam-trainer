package net.tecnoquia.android.examtrainer.ui.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min

/** Una barra del gráfico: un texto y su valor. */
data class BarItem(val label: String, val detail: String, val value: Int)

/**
 * Gráfico de líneas con una nota por punto, de izquierda a derecha en el orden recibido.
 * El eje vertical va al menos de 0 a 10; si hay notas negativas o mayores, se amplía.
 * Todo se dibuja a mano con `Canvas`: `size` es el tamaño del lienzo en píxeles y por eso se
 * convierten los `dp` con `toPx()`.
 */
@Composable
fun ScoreLineChart(scores: List<Double>, modifier: Modifier = Modifier) {
    if (scores.isEmpty()) return
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val labelStyle = MaterialTheme.typography.labelSmall.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    val measurer = rememberTextMeasurer()

    Canvas(modifier = modifier.fillMaxWidth().height(180.dp)) {
        val minValue = min(0.0, scores.min())
        val maxValue = max(10.0, scores.max())
        val leftPadding = 32.dp.toPx()
        val padding = 8.dp.toPx()
        val chartWidth = size.width - leftPadding - padding
        val chartHeight = size.height - 2 * padding

        fun xOf(index: Int): Float =
            if (scores.size == 1) leftPadding + chartWidth / 2
            else leftPadding + chartWidth * index / (scores.size - 1)

        fun yOf(value: Double): Float =
            padding + chartHeight * (1 - ((value - minValue) / (maxValue - minValue)).toFloat())

        // Líneas de referencia en 0 y en 10, con su etiqueta a la izquierda.
        for (level in listOf(0, 10)) {
            val y = yOf(level.toDouble())
            drawLine(gridColor, Offset(leftPadding, y), Offset(size.width - padding, y), 1.dp.toPx())
            val label = measurer.measure(level.toString(), labelStyle)
            drawText(label, topLeft = Offset(0f, y - label.size.height / 2f))
        }

        val path = Path()
        scores.forEachIndexed { index, score ->
            val point = Offset(xOf(index), yOf(score))
            if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
        }
        drawPath(path, lineColor, style = Stroke(width = 3.dp.toPx()))
        scores.forEachIndexed { index, score ->
            drawCircle(lineColor, radius = 4.dp.toPx(), center = Offset(xOf(index), yOf(score)))
        }
    }
}

/**
 * Barras horizontales: la más larga ocupa todo el ancho y las demás son proporcionales. El
 * texto se deja a Compose (así se ajusta si es largo) y solo la barra se dibuja en `Canvas`.
 */
@Composable
fun HorizontalBarChart(items: List<BarItem>, modifier: Modifier = Modifier) {
    val maxValue = items.maxOfOrNull { it.value } ?: return
    val barColor = MaterialTheme.colorScheme.error
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.forEach { item ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.label, style = MaterialTheme.typography.bodyMedium)
                Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
                    val corner = CornerRadius(size.height / 2)
                    drawRoundRect(trackColor, size = size, cornerRadius = corner)
                    val width = size.width * item.value / maxValue
                    drawRoundRect(barColor, size = Size(width, size.height), cornerRadius = corner)
                }
                Text(
                    text = item.detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
