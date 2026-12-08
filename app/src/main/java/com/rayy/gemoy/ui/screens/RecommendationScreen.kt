package com.rayy.gemoy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rayy.gemoy.R
import com.rayy.gemoy.ai.Assessment
import com.rayy.gemoy.ai.FactorScore
import com.rayy.gemoy.ai.ForecastAssessment
import com.rayy.gemoy.ai.PlantingStatus
import com.rayy.gemoy.ai.PlantingWindow
import com.rayy.gemoy.ui.GemoyUiState
import com.rayy.gemoy.ui.components.GemoyCard
import com.rayy.gemoy.ui.components.IconBubble
import com.rayy.gemoy.ui.components.LoadingBox
import com.rayy.gemoy.ui.components.ScoreBar
import com.rayy.gemoy.ui.components.ScreenHeader
import com.rayy.gemoy.ui.components.SectionTitle
import com.rayy.gemoy.ui.components.StatusBadge
import com.rayy.gemoy.ui.components.color
import com.rayy.gemoy.ui.components.container
import com.rayy.gemoy.ui.components.fill
import com.rayy.gemoy.ui.components.iconRes
import com.rayy.gemoy.ui.components.statusForScore
import com.rayy.gemoy.ui.components.text
import com.rayy.gemoy.ui.formatDayMonth
import com.rayy.gemoy.ui.formatDayName
import com.rayy.gemoy.ui.theme.Accent
import com.rayy.gemoy.ui.theme.AccentContainer
import com.rayy.gemoy.ui.theme.Ink600
import com.rayy.gemoy.ui.theme.Ink900
import com.rayy.gemoy.ui.theme.Outline
import com.rayy.gemoy.ui.theme.SoftBlue100
import com.rayy.gemoy.ui.theme.SoftBlue700
import com.rayy.gemoy.ui.theme.White
import com.rayy.gemoy.ui.withUnit

@Composable
fun RecommendationScreen(state: GemoyUiState, modifier: Modifier = Modifier) {
    val assessment = state.assessment
    val window = state.window
    if (assessment == null || window == null) {
        LoadingBox(modifier)
        return
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ScreenHeader(
            "Analisis & Rekomendasi",
            "Dihitung dari data sensor dan prakiraan kondisi lahan."
        )

        SummaryCard(assessment, window)

        SectionTitle("Skor per Faktor")
        GemoyCard(container = White) {
            assessment.factors.forEachIndexed { index, f ->
                if (index > 0) Spacer(Modifier.height(18.dp))
                FactorRow(f)
            }
        }
        Text(
            "Skor akhir = rata-rata berbobot: kelembapan tanah 30%, suhu tanah 25%, curah hujan 25%, suhu udara 20%.",
            style = MaterialTheme.typography.labelMedium,
            color = Ink600
        )

        SectionTitle("Prakiraan 7 Hari ke Depan")
        ForecastRow(state.forecast, window.bestDay)

        SectionTitle("Langkah yang Disarankan")
        GemoyCard {
            assessment.actions.forEachIndexed { index, action ->
                if (index > 0) Spacer(Modifier.height(12.dp))
                ActionItem(index + 1, action)
            }
        }

        Text(
            "Rekomendasi ini adalah alat bantu keputusan. Sesuaikan dengan kondisi lapangan, varietas benih, dan saran penyuluh pertanian setempat.",
            style = MaterialTheme.typography.labelMedium,
            color = Ink600
        )
    }
}

@Composable
private fun SummaryCard(assessment: Assessment, window: PlantingWindow) {
    val status = assessment.status
    GemoyCard(container = SoftBlue100) {
        StatusBadge(status.label, status.color(), status.container(), icon = status.iconRes())
        Spacer(Modifier.height(12.dp))
        Text(assessment.headline, style = MaterialTheme.typography.titleLarge, color = Ink900)
        Spacer(Modifier.height(6.dp))
        Text(assessment.summary, style = MaterialTheme.typography.bodyMedium, color = Ink600)
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(White)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBubble(R.drawable.ic_bulb, Accent, AccentContainer, bubbleSize = 32.dp, iconSize = 18.dp)
            Spacer(Modifier.width(10.dp))
            Text(window.message, style = MaterialTheme.typography.bodyMedium, color = Ink900)
        }
    }
}

@Composable
private fun FactorRow(f: FactorScore) {
    val status = statusForScore(f.score)
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(f.type.iconRes(), SoftBlue700, SoftBlue100, bubbleSize = 32.dp, iconSize = 18.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(f.type.label, style = MaterialTheme.typography.labelLarge, color = Ink900)
                Text(
                    f.type.withUnit(f.value),
                    style = MaterialTheme.typography.labelMedium,
                    color = Ink600
                )
            }
            Text(
                "${f.score}",
                style = MaterialTheme.typography.titleMedium,
                color = status.color()
            )
            Spacer(Modifier.width(8.dp))
            StatusBadge(f.level.text(), status.color(), status.container())
        }
        Spacer(Modifier.height(10.dp))
        ScoreBar(f.score, status.fill())
        Spacer(Modifier.height(6.dp))
        Text(f.note, style = MaterialTheme.typography.labelMedium, color = Ink600)
    }
}

@Composable
private fun ForecastRow(forecast: List<ForecastAssessment>, best: ForecastAssessment?) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        forecast.forEach { item ->
            val status = item.status
            val isBest = best != null && best.day.dayOffset == item.day.dayOffset
            Column(
                Modifier
                    .width(82.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isBest) AccentContainer else White)
                    .border(
                        BorderStroke(if (isBest) 1.5.dp else 1.dp, if (isBest) Accent else Outline),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    formatDayName(item.day.timeMillis),
                    style = MaterialTheme.typography.labelMedium,
                    color = Ink600
                )
                Text(
                    formatDayMonth(item.day.timeMillis),
                    style = MaterialTheme.typography.labelLarge,
                    color = Ink900
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(status.container()),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "${item.score}",
                        style = MaterialTheme.typography.titleMedium,
                        color = status.color()
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    when (status) {
                        PlantingStatus.PLANT_NOW -> "Tanam"
                        PlantingStatus.WAIT -> "Tunggu"
                        PlantingStatus.DELAY -> "Tunda"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = status.color(),
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ActionItem(number: Int, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(White),
            contentAlignment = Alignment.Center
        ) {
            Text("$number", style = MaterialTheme.typography.labelMedium, color = SoftBlue700)
        }
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = Ink900)
    }
}
