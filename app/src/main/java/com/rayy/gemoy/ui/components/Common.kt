package com.rayy.gemoy.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rayy.gemoy.data.SensorType
import com.rayy.gemoy.ui.theme.Accent
import com.rayy.gemoy.ui.theme.Ink600
import com.rayy.gemoy.ui.theme.Ink900
import com.rayy.gemoy.ui.theme.Outline
import com.rayy.gemoy.ui.theme.SoftBlue100
import com.rayy.gemoy.ui.theme.SoftBlue200
import com.rayy.gemoy.ui.theme.SoftBlue50
import com.rayy.gemoy.ui.theme.White

@Composable
fun GemoyCard(
    modifier: Modifier = Modifier,
    container: Color = SoftBlue50,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = container),
        border = BorderStroke(1.dp, Outline)
    ) {
        Column(Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun ScreenHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, color = Ink900)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Ink600)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier = modifier, style = MaterialTheme.typography.titleMedium, color = Ink900)
}

@Composable
fun IconBubble(
    @DrawableRes icon: Int,
    tint: Color,
    background: Color,
    modifier: Modifier = Modifier,
    bubbleSize: Dp = 40.dp,
    iconSize: Dp = 22.dp
) {
    Box(
        modifier = modifier
            .size(bubbleSize)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
    }
}

@Composable
fun StatusBadge(
    text: String,
    color: Color,
    container: Color,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(container)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(text, color = color, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Accent)
    }
}

/** Gauge setengah-lingkaran 270° untuk skor kesesuaian 0-100. */
@Composable
fun ScoreGauge(
    score: Int,
    color: Color,
    modifier: Modifier = Modifier,
    diameter: Dp = 108.dp,
    strokeWidth: Dp = 11.dp
) {
    val progress by animateFloatAsState(
        targetValue = score.coerceIn(0, 100) / 100f,
        animationSpec = tween(durationMillis = 900),
        label = "scoreGauge"
    )
    Box(modifier.size(diameter), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val topLeft = Offset(stroke / 2, stroke / 2)
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(
                color = SoftBlue200,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = color,
                startAngle = 135f,
                sweepAngle = 270f * progress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$score", style = MaterialTheme.typography.headlineMedium, color = Ink900)
            Text("dari 100", style = MaterialTheme.typography.labelSmall, color = Ink600)
        }
    }
}

/** Bar horizontal untuk skor faktor. */
@Composable
fun ScoreBar(score: Int, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(SoftBlue100)
    ) {
        Box(
            Modifier
                .fillMaxWidth(score.coerceIn(0, 100) / 100f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
    }
}

/** Posisi nilai sensor terhadap rentang ideal jagung. */
@Composable
fun RangeIndicator(type: SensorType, value: Double, markerColor: Color, modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .fillMaxWidth()
            .height(16.dp)
    ) {
        val w = this.size.width
        val h = this.size.height
        val trackH = 8.dp.toPx()
        val top = (h - trackH) / 2
        val r = h / 2

        fun xOf(v: Double): Float =
            (((v - type.min) / (type.max - type.min)).coerceIn(0.0, 1.0) * w).toFloat()

        drawRoundRect(SoftBlue100, Offset(0f, top), Size(w, trackH), CornerRadius(trackH / 2))
        drawRoundRect(
            Accent.copy(alpha = 0.35f),
            Offset(xOf(type.optLow), top),
            Size(xOf(type.optHigh) - xOf(type.optLow), trackH),
            CornerRadius(trackH / 2)
        )
        val cx = xOf(value).coerceIn(r, w - r)
        drawCircle(White, radius = r, center = Offset(cx, h / 2))
        drawCircle(markerColor, radius = r - 2.dp.toPx(), center = Offset(cx, h / 2))
    }
}
