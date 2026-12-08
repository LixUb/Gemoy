package com.rayy.gemoy.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.rayy.gemoy.R
import com.rayy.gemoy.ai.Level
import com.rayy.gemoy.ai.PlantingStatus
import com.rayy.gemoy.data.SensorType
import com.rayy.gemoy.ui.theme.Accent
import com.rayy.gemoy.ui.theme.AccentContainer
import com.rayy.gemoy.ui.theme.AccentDark
import com.rayy.gemoy.ui.theme.Danger
import com.rayy.gemoy.ui.theme.DangerContainer
import com.rayy.gemoy.ui.theme.DangerText
import com.rayy.gemoy.ui.theme.Warning
import com.rayy.gemoy.ui.theme.WarningContainer
import com.rayy.gemoy.ui.theme.WarningText

@DrawableRes
fun SensorType.iconRes(): Int = when (this) {
    SensorType.SOIL_MOISTURE -> R.drawable.ic_drop
    SensorType.AIR_TEMP -> R.drawable.ic_thermo
    SensorType.SOIL_TEMP -> R.drawable.ic_sprout
    SensorType.RAINFALL -> R.drawable.ic_cloud
}

/** Warna isi (gauge, bar). */
fun PlantingStatus.fill(): Color = when (this) {
    PlantingStatus.PLANT_NOW -> Accent
    PlantingStatus.WAIT -> Warning
    PlantingStatus.DELAY -> Danger
}

/** Warna teks / ikon yang kontras di atas [container]. */
fun PlantingStatus.color(): Color = when (this) {
    PlantingStatus.PLANT_NOW -> AccentDark
    PlantingStatus.WAIT -> WarningText
    PlantingStatus.DELAY -> DangerText
}

fun PlantingStatus.container(): Color = when (this) {
    PlantingStatus.PLANT_NOW -> AccentContainer
    PlantingStatus.WAIT -> WarningContainer
    PlantingStatus.DELAY -> DangerContainer
}

@DrawableRes
fun PlantingStatus.iconRes(): Int = when (this) {
    PlantingStatus.PLANT_NOW -> R.drawable.ic_check
    PlantingStatus.WAIT -> R.drawable.ic_warning
    PlantingStatus.DELAY -> R.drawable.ic_close
}

/** Skor faktor (0-100) dipetakan ke tingkat status yang sama. */
fun statusForScore(score: Int): PlantingStatus = when {
    score >= 75 -> PlantingStatus.PLANT_NOW
    score >= 40 -> PlantingStatus.WAIT
    else -> PlantingStatus.DELAY
}

fun Level.text(): String = when (this) {
    Level.LOW -> "Rendah"
    Level.OPTIMAL -> "Ideal"
    Level.HIGH -> "Tinggi"
}
