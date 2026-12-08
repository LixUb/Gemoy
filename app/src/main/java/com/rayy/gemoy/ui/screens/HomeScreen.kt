package com.rayy.gemoy.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rayy.gemoy.R
import com.rayy.gemoy.ai.Assessment
import com.rayy.gemoy.ai.FactorScore
import com.rayy.gemoy.ai.PlantingWindow
import com.rayy.gemoy.ui.GemoyUiState
import com.rayy.gemoy.ui.components.GemoyCard
import com.rayy.gemoy.ui.components.IconBubble
import com.rayy.gemoy.ui.components.LoadingBox
import com.rayy.gemoy.ui.components.ScoreGauge
import com.rayy.gemoy.ui.components.SectionTitle
import com.rayy.gemoy.ui.components.StatusBadge
import com.rayy.gemoy.ui.components.color
import com.rayy.gemoy.ui.components.container
import com.rayy.gemoy.ui.components.fill
import com.rayy.gemoy.ui.components.iconRes
import com.rayy.gemoy.ui.components.statusForScore
import com.rayy.gemoy.ui.components.text
import com.rayy.gemoy.ui.formatTime
import com.rayy.gemoy.ui.greeting
import com.rayy.gemoy.ui.theme.Accent
import com.rayy.gemoy.ui.theme.AccentContainer
import com.rayy.gemoy.ui.theme.Ink600
import com.rayy.gemoy.ui.theme.Ink900
import com.rayy.gemoy.ui.theme.Outline
import com.rayy.gemoy.ui.theme.SoftBlue100
import com.rayy.gemoy.ui.theme.SoftBlue50
import com.rayy.gemoy.ui.theme.SoftBlue700
import com.rayy.gemoy.ui.theme.Warning
import com.rayy.gemoy.ui.theme.White
import com.rayy.gemoy.ui.withUnit

@Composable
fun HomeScreen(
    state: GemoyUiState,
    onRefresh: () -> Unit,
    onOpenAnalysis: () -> Unit,
    onOpenMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snapshot = state.snapshot
    val assessment = state.assessment
    val window = state.window
    if (snapshot == null || assessment == null || window == null) {
        LoadingBox(modifier)
        return
    }

    // Indikator tarik-untuk-memuat hanya untuk tarikan pengguna, bukan refresh otomatis tiap 30 detik.
    var pulling by remember { mutableStateOf(false) }
    LaunchedEffect(state.isRefreshing) {
        if (!state.isRefreshing) pulling = false
    }

    PullToRefreshBox(
        isRefreshing = pulling,
        onRefresh = {
            pulling = true
            onRefresh()
        },
        modifier = modifier.fillMaxSize()
    ) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        HomeHeader()
        RecommendationHero(assessment, window, onOpenAnalysis)

        SectionTitle("Kondisi Lahan Saat Ini")
        val factors = assessment.factors
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            factors.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { f -> SensorCard(f, Modifier.weight(1f)) }
                }
            }
        }

        LocationCard(onOpenMap)

        SyncRow(
            lastUpdated = snapshot.timestamp,
            errorMessage = state.errorMessage,
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh
        )
    }
    }
}

@Composable
private fun HomeHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(R.drawable.ic_sprout, Accent, AccentContainer, bubbleSize = 36.dp, iconSize = 20.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                "GEMOY",
                style = MaterialTheme.typography.titleMedium,
                color = SoftBlue700,
                fontWeight = FontWeight.Bold
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(greeting(), style = MaterialTheme.typography.bodyMedium, color = Ink600)
            Text("Lahan Jagung Blok A", style = MaterialTheme.typography.headlineSmall, color = Ink900)
        }
    }
}

@Composable
private fun RecommendationHero(
    assessment: Assessment,
    window: PlantingWindow,
    onOpenAnalysis: () -> Unit
) {
    val status = assessment.status
    GemoyCard(container = SoftBlue100) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusBadge(
                text = status.label,
                color = status.color(),
                container = status.container(),
                icon = status.iconRes()
            )
            Spacer(Modifier.weight(1f))
            Text("Rekomendasi hari ini", style = MaterialTheme.typography.labelMedium, color = Ink600)
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(assessment.headline, style = MaterialTheme.typography.titleLarge, color = Ink900)
                Text(assessment.summary, style = MaterialTheme.typography.bodyMedium, color = Ink600)
            }
            Spacer(Modifier.width(12.dp))
            ScoreGauge(score = assessment.overallScore, color = status.fill())
        }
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
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onOpenAnalysis,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent)
        ) {
            Text("Lihat Analisis Lengkap", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun SensorCard(factor: FactorScore, modifier: Modifier = Modifier) {
    val status = statusForScore(factor.score)
    GemoyCard(modifier = modifier) {
        IconBubble(
            icon = factor.type.iconRes(),
            tint = SoftBlue700,
            background = SoftBlue100
        )
        Spacer(Modifier.height(12.dp))
        Text(factor.type.shortLabel, style = MaterialTheme.typography.labelMedium, color = Ink600)
        Spacer(Modifier.height(2.dp))
        Text(
            factor.type.withUnit(factor.value),
            style = MaterialTheme.typography.headlineSmall,
            color = Ink900
        )
        Spacer(Modifier.height(10.dp))
        StatusBadge(
            text = factor.level.text(),
            color = status.color(),
            container = status.container()
        )
    }
}

@Composable
private fun SyncRow(
    lastUpdated: Long,
    errorMessage: String?,
    isRefreshing: Boolean,
    onRefresh: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SoftBlue50)
            .padding(start = 14.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (errorMessage == null) Accent else Warning)
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (errorMessage == null) "Sensor terhubung" else "Pembaruan gagal",
                style = MaterialTheme.typography.labelLarge,
                color = Ink900
            )
            Text(
                errorMessage ?: "Diperbarui pukul ${formatTime(lastUpdated)}",
                style = MaterialTheme.typography.labelMedium,
                color = Ink600
            )
        }
        IconButton(onClick = onRefresh, enabled = !isRefreshing) {
            if (isRefreshing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Accent
                )
            } else {
                Icon(
                    painterResource(R.drawable.ic_refresh),
                    contentDescription = "Perbarui data",
                    tint = SoftBlue700
                )
            }
        }
    }
}

@Composable
private fun LocationCard(onOpenMap: () -> Unit) {
    GemoyCard(container = White) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(R.drawable.ic_map, SoftBlue700, SoftBlue100, bubbleSize = 40.dp, iconSize = 22.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Lokasi Lahan", style = MaterialTheme.typography.titleMedium, color = Ink900)
                Text(
                    "Lihat di peta atau buka rute di Google Maps.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink600
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onOpenMap,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent)
            ) {
                Text("Peta", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
