package com.rayy.gemoy.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.rayy.gemoy.ui.theme.Accent
import com.rayy.gemoy.ui.theme.Outline
import com.rayy.gemoy.ui.theme.SoftBlue700
import com.rayy.gemoy.ui.theme.White

/**
 * Grafik tren sederhana (garis atau batang) yang digambar dengan Canvas,
 * lengkap dengan pita hijau transparan untuk rentang ideal.
 */
@Composable
fun TrendChart(
    values: List<Double>,
    idealLow: Double,
    idealHigh: Double,
    isBar: Boolean,
    modifier: Modifier = Modifier,
    color: Color = SoftBlue700
) {
    if (values.size < 2) return

    Canvas(
        modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        val w = this.size.width
        val h = this.size.height
        val padX = 8.dp.toPx()

        var lo = minOf(values.min(), idealLow)
        var hi = maxOf(values.max(), idealHigh)
        val pad = (hi - lo) * 0.12
        lo = if (isBar) 0.0 else lo - pad
        hi += pad
        val range = (hi - lo).coerceAtLeast(1e-6)

        fun yOf(v: Double): Float = (h - ((v - lo) / range * h)).toFloat()

        // garis bantu
        for (i in 0..3) {
            val y = h * i / 3f
            drawLine(Outline, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
        }

        // pita rentang ideal
        val bandTop = yOf(idealHigh)
        val bandBottom = yOf(idealLow)
        drawRect(Accent.copy(alpha = 0.10f), Offset(0f, bandTop), Size(w, bandBottom - bandTop))

        if (isBar) {
            val slot = w / values.size
            val barW = slot * 0.5f
            values.forEachIndexed { i, v ->
                val top = yOf(v)
                drawRoundRect(
                    color = color,
                    topLeft = Offset(slot * i + (slot - barW) / 2, top),
                    size = Size(barW, h - top),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
            }
        } else {
            val stepX = (w - 2 * padX) / (values.size - 1)
            val line = Path()
            val fill = Path()
            values.forEachIndexed { i, v ->
                val x = padX + stepX * i
                val y = yOf(v)
                if (i == 0) {
                    line.moveTo(x, y)
                    fill.moveTo(x, h)
                    fill.lineTo(x, y)
                } else {
                    line.lineTo(x, y)
                    fill.lineTo(x, y)
                }
            }
            fill.lineTo(padX + stepX * (values.size - 1), h)
            fill.close()

            drawPath(fill, Brush.verticalGradient(listOf(color.copy(alpha = 0.25f), Color.Transparent)))
            drawPath(
                line,
                color,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            val lastCenter = Offset(padX + stepX * (values.size - 1), yOf(values.last()))
            drawCircle(White, 6.dp.toPx(), lastCenter)
            drawCircle(color, 4.dp.toPx(), lastCenter)
        }
    }
}
