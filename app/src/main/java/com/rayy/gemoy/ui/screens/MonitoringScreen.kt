package com.rayy.gemoy.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.rayy.gemoy.ai.FactorScore
import com.rayy.gemoy.data.SensorSnapshot
import com.rayy.gemoy.data.SensorType
import com.rayy.gemoy.ui.GemoyUiState
import com.rayy.gemoy.ui.components.GemoyCard
import com.rayy.gemoy.ui.components.IconBubble
import com.rayy.gemoy.ui.components.LoadingBox
import com.rayy.gemoy.ui.components.RangeIndicator
import com.rayy.gemoy.ui.components.ScreenHeader
import com.rayy.gemoy.ui.components.SectionTitle
import com.rayy.gemoy.ui.components.StatusBadge
import com.rayy.gemoy.ui.components.TrendChart
import com.rayy.gemoy.ui.components.color
import com.rayy.gemoy.ui.components.container
import com.rayy.gemoy.ui.components.fill
import com.rayy.gemoy.ui.components.iconRes
import com.rayy.gemoy.ui.components.statusForScore
import com.rayy.gemoy.ui.components.text
import com.rayy.gemoy.ui.formatDayMonth
import com.rayy.gemoy.ui.formatNumber
import com.rayy.gemoy.ui.formatTime
import com.rayy.gemoy.ui.idealRangeText
import com.rayy.gemoy.ui.theme.Accent
import com.rayy.gemoy.ui.theme.Ink600
import com.rayy.gemoy.ui.theme.Ink900
import com.rayy.gemoy.ui.theme.SoftBlue100
import com.rayy.gemoy.ui.theme.SoftBlue700
import com.rayy.gemoy.ui.theme.White
import com.rayy.gemoy.ui.withUnit

@Composable
fun MonitoringScreen(state: GemoyUiState, modifier: Modifier = Modifier) {
    val snapshot = state.snapshot
    val assessment = state.assessment
    if (snapshot == null || assessment == null) {
        LoadingBox(modifier)
        return
    }

    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val types = SensorType.entries
    val selected = types[selectedIndex]
    val factor = assessment.factors.first { it.type == selected }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ScreenHeader("Monitoring Lahan", "Pantau data sensor IoT secara berkala.")

        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            types.forEachIndexed { index, type ->
                FilterChip(
                    selected = index == selectedIndex,
                    onClick = { selectedIndex = index },
                    label = { Text(type.shortLabel) },
                    leadingIcon = {
                        Icon(
                            painterResource(type.iconRes()),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SoftBlue100,
                        selectedLabelColor = SoftBlue700,
                        selectedLeadingIconColor = SoftBlue700
                    )
                )
            }
        }

        ChartCard(selected, factor, snapshot)

        SectionTitle("Ringkasan Parameter")
        GemoyCard {
            assessment.factors.forEachIndexed { index, f ->
                if (index > 0) {
                    HorizontalDivider(Modifier.padding(vertical = 14.dp), color = SoftBlue100)
                }
                ParameterRow(f)
            }
        }
        Text(
            "Pita hijau pada indikator menunjukkan rentang ideal untuk tanam jagung.",
            style = MaterialTheme.typography.labelMedium,
            color = Ink600
        )
    }
}

@Composable
private fun ChartCard(type: SensorType, factor: FactorScore, snapshot: SensorSnapshot) {
    val status = statusForScore(factor.score)
    val values = snapshot.series(type)
    val isRain = type == SensorType.RAINFALL

    GemoyCard(container = White) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(type.label, style = MaterialTheme.typography.labelLarge, color = Ink600)
                Spacer(Modifier.height(2.dp))
                Text(
                    type.withUnit(factor.value),
                    style = MaterialTheme.typography.headlineLarge,
                    color = Ink900
                )
            }
            StatusBadge(factor.level.text(), status.color(), status.container())
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "Rentang ideal: ${type.idealRangeText()}",
            style = MaterialTheme.typography.bodyMedium,
            color = Ink600
        )
        Spacer(Modifier.height(16.dp))
        Text(
            if (isRain) "Curah hujan harian, 7 hari terakhir (mm)" else "Tren 24 jam terakhir",
            style = MaterialTheme.typography.labelMedium,
            color = Ink600
        )
        Spacer(Modifier.height(8.dp))

        // Rentang ideal curah hujan 7 hari dibagi 7 agar sebanding dengan batang harian.
        val bandLow = if (isRain) type.optLow / 7 else type.optLow
        val bandHigh = if (isRain) type.optHigh / 7 else type.optHigh
        TrendChart(
            values = values,
            idealLow = bandLow,
            idealHigh = bandHigh,
            isBar = isRain,
            color = SoftBlue700
        )
        Spacer(Modifier.height(6.dp))

        val labels = if (isRain) {
            val now = snapshot.timestamp
            val day = 86_400_000L
            listOf(
                formatDayMonth(now - 6 * day),
                formatDayMonth(now - 3 * day),
                formatDayMonth(now)
            )
        } else {
            listOf(
                formatTime(snapshot.hourly.first().timeMillis),
                formatTime(snapshot.hourly[snapshot.hourly.size / 2].timeMillis),
                formatTime(snapshot.hourly.last().timeMillis)
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            labels.forEach {
                Text(it, style = MaterialTheme.typography.labelSmall, color = Ink600)
            }
        }

        HorizontalDivider(Modifier.padding(vertical = 14.dp), color = SoftBlue100)

        val decimals = if (isRain || type == SensorType.SOIL_MOISTURE) 0 else 1
        val suffix = if (isRain) " mm/hari" else type.unit
        Row(Modifier.fillMaxWidth()) {
            StatItem("Terendah", "${formatNumber(values.min(), decimals)}$suffix", Modifier.weight(1f))
            StatItem("Rata-rata", "${formatNumber(values.average(), decimals)}$suffix", Modifier.weight(1f))
            StatItem("Tertinggi", "${formatNumber(values.max(), decimals)}$suffix", Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Ink600)
        Text(value, style = MaterialTheme.typography.titleMedium, color = Ink900)
    }
}

@Composable
private fun ParameterRow(f: FactorScore) {
    val status = statusForScore(f.score)
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(f.type.iconRes(), SoftBlue700, SoftBlue100, bubbleSize = 36.dp, iconSize = 20.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(f.type.label, style = MaterialTheme.typography.labelLarge, color = Ink900)
                Text(
                    "Ideal ${f.type.idealRangeText()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Ink600
                )
            }
            Text(
                f.type.withUnit(f.value),
                style = MaterialTheme.typography.titleMedium,
                color = Ink900
            )
        }
        Spacer(Modifier.height(10.dp))
        RangeIndicator(f.type, f.value, markerColor = status.fill())
    }
}
