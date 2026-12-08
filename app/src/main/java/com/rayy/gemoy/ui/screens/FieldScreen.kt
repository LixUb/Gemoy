package com.rayy.gemoy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.rayy.gemoy.data.FieldRepository
import com.rayy.gemoy.ui.formatNumber
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.rayy.gemoy.R
import com.rayy.gemoy.data.Scenario
import com.rayy.gemoy.data.SensorType
import com.rayy.gemoy.ui.GemoyUiState
import com.rayy.gemoy.ui.components.GemoyCard
import com.rayy.gemoy.ui.components.IconBubble
import com.rayy.gemoy.ui.components.ScreenHeader
import com.rayy.gemoy.ui.components.SectionTitle
import com.rayy.gemoy.ui.components.StatusBadge
import com.rayy.gemoy.ui.components.iconRes
import com.rayy.gemoy.ui.theme.Accent
import com.rayy.gemoy.ui.theme.AccentContainer
import com.rayy.gemoy.ui.theme.AccentDark
import com.rayy.gemoy.ui.theme.Ink600
import com.rayy.gemoy.ui.theme.Ink900
import com.rayy.gemoy.ui.theme.SoftBlue100
import com.rayy.gemoy.ui.theme.SoftBlue700
import com.rayy.gemoy.ui.theme.White

private data class HowItWorksStep(val title: String, val description: String)

private val howItWorks = listOf(
    HowItWorksStep("Pengumpulan data sensor IoT", "Sensor mengukur kelembapan tanah, suhu udara, suhu tanah, dan curah hujan."),
    HowItWorksStep("Pengiriman data ke sistem", "Data dikirim ke server atau database secara berkala."),
    HowItWorksStep("Analisis menggunakan AI", "Data lingkungan dan pola cuaca diolah untuk menilai kesesuaian lahan."),
    HowItWorksStep("Rekomendasi waktu tanam", "Sistem menyarankan mulai menanam sekarang atau menunggu."),
    HowItWorksStep("Monitoring dan evaluasi", "Petani memantau lahan dan menerima pembaruan rekomendasi.")
)

@Composable
fun FieldScreen(
    state: GemoyUiState,
    onSelectScenario: (Scenario) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ScreenHeader("Lahan & Perangkat", "Informasi lahan, node sensor, dan cara kerja GEMOY.")

        FieldInfoCard()
        DeviceCard()

        SectionTitle("Mode Demo")
        ScenarioCard(state.scenario, onSelectScenario)

        SectionTitle("Cara Kerja GEMOY")
        HowItWorksCard()

        Text(
            "GEMOY MVP v1.0 • Data pada versi ini adalah simulasi.",
            style = MaterialTheme.typography.labelMedium,
            color = Ink600
        )
    }
}

@Composable
private fun FieldInfoCard() {
    val context = LocalContext.current
    val totalArea = remember { FieldRepository.loadPlots(context).sumOf { it.areaSquareMeters } }
    GemoyCard(container = SoftBlue100) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(R.drawable.ic_field, SoftBlue700, White, bubbleSize = 44.dp, iconSize = 24.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Lahan Jagung Blok A", style = MaterialTheme.typography.titleMedium, color = Ink900)
                Text("Persiapan tanam", style = MaterialTheme.typography.bodyMedium, color = Ink600)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth()) {
            InfoItem(
                "Luas",
                if (totalArea > 0) "${formatNumber(totalArea / 10_000.0, 2)} ha" else "Belum dipetakan",
                Modifier.weight(1f)
            )
            InfoItem("Komoditas", "Jagung", Modifier.weight(1f))
            InfoItem("Sensor", "4 aktif", Modifier.weight(1f))
        }
    }
}

@Composable
private fun InfoItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Ink600)
        Text(value, style = MaterialTheme.typography.titleMedium, color = Ink900)
    }
}

@Composable
private fun DeviceCard() {
    GemoyCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("GEMOY-Node-01", style = MaterialTheme.typography.titleMedium, color = Ink900)
                Text(
                    "Baterai 87% • Sinyal baik • Kirim tiap 30 detik",
                    style = MaterialTheme.typography.labelMedium,
                    color = Ink600
                )
            }
            StatusBadge("Online", AccentDark, AccentContainer)
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp), color = SoftBlue100)
        SensorType.entries.forEachIndexed { index, type ->
            if (index > 0) Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBubble(type.iconRes(), SoftBlue700, SoftBlue100, bubbleSize = 32.dp, iconSize = 18.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    type.label,
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink900
                )
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Accent)
                )
                Spacer(Modifier.width(6.dp))
                Text("Aktif", style = MaterialTheme.typography.labelMedium, color = Ink600)
            }
        }
    }
}

@Composable
private fun ScenarioCard(current: Scenario, onSelect: (Scenario) -> Unit) {
    GemoyCard(container = White) {
        Text(
            "Pilih skenario untuk mensimulasikan data sensor dan melihat bagaimana rekomendasi berubah.",
            style = MaterialTheme.typography.bodyMedium,
            color = Ink600
        )
        Spacer(Modifier.height(8.dp))
        Scenario.entries.forEach { scenario ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(scenario) }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = scenario == current,
                    onClick = { onSelect(scenario) },
                    colors = RadioButtonDefaults.colors(selectedColor = Accent)
                )
                Column(Modifier.weight(1f)) {
                    Text(scenario.label, style = MaterialTheme.typography.labelLarge, color = Ink900)
                    Text(
                        scenario.description,
                        style = MaterialTheme.typography.labelMedium,
                        color = Ink600
                    )
                }
            }
        }
    }
}

@Composable
private fun HowItWorksCard() {
    GemoyCard {
        howItWorks.forEachIndexed { index, step ->
            if (index > 0) Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(SoftBlue100),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "${index + 1}",
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftBlue700
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(step.title, style = MaterialTheme.typography.labelLarge, color = Ink900)
                    Text(step.description, style = MaterialTheme.typography.bodyMedium, color = Ink600)
                }
            }
        }
    }
}
