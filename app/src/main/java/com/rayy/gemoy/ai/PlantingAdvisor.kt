package com.rayy.gemoy.ai

import com.rayy.gemoy.data.Conditions
import com.rayy.gemoy.data.ForecastDay
import com.rayy.gemoy.data.SensorType
import kotlin.math.roundToInt

enum class PlantingStatus(val label: String) {
    PLANT_NOW("Waktu Tanam Tepat"),
    WAIT("Tunggu Sebentar"),
    DELAY("Tunda Penanaman")
}

enum class Level { LOW, OPTIMAL, HIGH }

data class FactorScore(
    val type: SensorType,
    val value: Double,
    val score: Int,
    val level: Level,
    val note: String
)

data class Assessment(
    val overallScore: Int,
    val status: PlantingStatus,
    val factors: List<FactorScore>,
    val headline: String,
    val summary: String,
    val actions: List<String>
)

data class ForecastAssessment(
    val day: ForecastDay,
    val score: Int,
    val status: PlantingStatus
)

data class PlantingWindow(
    val message: String,
    val bestDay: ForecastAssessment?
)

/**
 * Mesin analisis kesesuaian lahan untuk penanaman jagung.
 *
 * MVP ini memakai model skoring berbobot (fuzzy / trapezoid membership) yang berjalan di perangkat,
 * sehingga hasilnya transparan dan dapat dijelaskan ke petani. Antarmuka [assess] dapat diganti
 * dengan model machine learning (mis. TensorFlow Lite atau API server) setelah data historis
 * lahan terkumpul, tanpa mengubah UI.
 */
object PlantingAdvisor {

    fun membership(value: Double, t: SensorType): Double = when {
        value <= t.min || value >= t.max -> 0.0
        value < t.optLow -> (value - t.min) / (t.optLow - t.min)
        value <= t.optHigh -> 1.0
        else -> (t.max - value) / (t.max - t.optHigh)
    }

    fun levelOf(value: Double, t: SensorType): Level = when {
        value < t.optLow -> Level.LOW
        value > t.optHigh -> Level.HIGH
        else -> Level.OPTIMAL
    }

    fun statusOf(overall: Int, weakestFactor: Int): PlantingStatus = when {
        weakestFactor < 25 -> PlantingStatus.DELAY
        overall >= 75 && weakestFactor >= 50 -> PlantingStatus.PLANT_NOW
        overall >= 55 -> PlantingStatus.WAIT
        else -> PlantingStatus.DELAY
    }

    fun assess(c: Conditions): Assessment {
        val factors = SensorType.entries.map { type ->
            val v = c.valueOf(type)
            val level = levelOf(v, type)
            FactorScore(
                type = type,
                value = v,
                score = (membership(v, type) * 100).roundToInt(),
                level = level,
                note = noteFor(type, level)
            )
        }

        val overall = SensorType.entries.sumOf { t ->
            factors.first { it.type == t }.score * t.weight
        }.roundToInt()
        val weakest = factors.minOf { it.score }
        val status = statusOf(overall, weakest)

        val problems = factors.filter { it.level != Level.OPTIMAL && it.score < 75 }
        val problemNames = problems.joinToString(", ") { it.type.shortLabel.lowercase() }

        val (headline, summary) = when (status) {
            PlantingStatus.PLANT_NOW -> Pair(
                "Kondisi sesuai untuk mulai menanam",
                "Seluruh parameter lingkungan mendukung perkecambahan dan pertumbuhan awal jagung."
            )
            PlantingStatus.WAIT -> Pair(
                "Sebaiknya tunggu sebentar",
                if (problems.isEmpty()) "Beberapa parameter mendekati batas ideal."
                else "Parameter yang belum ideal: $problemNames."
            )
            PlantingStatus.DELAY -> Pair(
                "Belum sesuai, tunda penanaman",
                if (problems.isEmpty()) "Kondisi lahan belum mendukung."
                else "Parameter yang belum mendukung: $problemNames."
            )
        }

        return Assessment(overall, status, factors, headline, summary, actionsFor(status, factors))
    }

    fun assessForecast(days: List<ForecastDay>): List<ForecastAssessment> = days.map {
        val a = assess(it.conditions)
        ForecastAssessment(it, a.overallScore, a.status)
    }

    fun planningWindow(current: Assessment, forecast: List<ForecastAssessment>): PlantingWindow {
        if (current.status == PlantingStatus.PLANT_NOW) {
            return PlantingWindow(
                "Kondisi saat ini sesuai. Waktu terbaik mulai tanam: 1–3 hari ke depan.",
                forecast.firstOrNull()
            )
        }
        val firstGood = forecast.firstOrNull { it.status == PlantingStatus.PLANT_NOW }
        if (firstGood != null) {
            return PlantingWindow(
                "Kondisi diperkirakan sesuai tanam dalam ${firstGood.day.dayOffset} hari.",
                firstGood
            )
        }
        val best = forecast.maxByOrNull { it.score }
        return if (best != null && best.score >= 55) {
            PlantingWindow(
                "Belum ada hari yang ideal. Kondisi terbaik diperkirakan dalam ${best.day.dayOffset} hari (skor ${best.score}).",
                best
            )
        } else {
            PlantingWindow(
                "Belum ada jendela tanam yang sesuai dalam 7 hari ke depan. Tunda dan pantau terus.",
                null
            )
        }
    }

    private fun noteFor(t: SensorType, level: Level): String = when (t) {
        SensorType.SOIL_MOISTURE -> when (level) {
            Level.LOW -> "Tanah terlalu kering untuk perkecambahan."
            Level.OPTIMAL -> "Kelembapan tanah dalam rentang ideal."
            Level.HIGH -> "Tanah terlalu basah, risiko benih busuk."
        }
        SensorType.AIR_TEMP -> when (level) {
            Level.LOW -> "Suhu udara rendah, pertumbuhan awal melambat."
            Level.OPTIMAL -> "Suhu udara dalam rentang ideal."
            Level.HIGH -> "Suhu udara tinggi, bibit rentan stres panas."
        }
        SensorType.SOIL_TEMP -> when (level) {
            Level.LOW -> "Tanah terlalu dingin untuk perkecambahan."
            Level.OPTIMAL -> "Suhu tanah dalam rentang ideal."
            Level.HIGH -> "Tanah terlalu panas, dapat menghambat akar."
        }
        SensorType.RAINFALL -> when (level) {
            Level.LOW -> "Cadangan air dari hujan belum memadai."
            Level.OPTIMAL -> "Curah hujan cukup untuk awal tanam."
            Level.HIGH -> "Curah hujan berlebih, lahan rawan tergenang."
        }
    }

    private fun actionsFor(status: PlantingStatus, factors: List<FactorScore>): List<String> {
        val actions = mutableListOf<String>()
        for (f in factors) {
            val t = f.type
            val lo = t.optLow.toInt()
            val hi = t.optHigh.toInt()
            when (t to f.level) {
                SensorType.SOIL_MOISTURE to Level.LOW ->
                    actions += "Siapkan irigasi atau tunggu hujan sampai kelembapan tanah ≥ $lo%."
                SensorType.SOIL_MOISTURE to Level.HIGH ->
                    actions += "Perbaiki drainase dan tunda tanam sampai kelembapan tanah < $hi%."
                SensorType.AIR_TEMP to Level.LOW ->
                    actions += "Tunda tanam sampai suhu udara kembali hangat (≥ $lo°C)."
                SensorType.AIR_TEMP to Level.HIGH ->
                    actions += "Tanam pada sore hari saat suhu < $hi°C dan gunakan mulsa."
                SensorType.SOIL_TEMP to Level.LOW ->
                    actions += "Tunggu suhu tanah ≥ $lo°C agar benih berkecambah merata."
                SensorType.SOIL_TEMP to Level.HIGH ->
                    actions += "Gunakan mulsa dan penyiraman ringan agar suhu tanah < $hi°C."
                SensorType.RAINFALL to Level.LOW ->
                    actions += "Curah hujan 7 hari < $lo mm; siapkan sumber air cadangan."
                SensorType.RAINFALL to Level.HIGH ->
                    actions += "Buat bedengan dan saluran drainase untuk mencegah genangan."
                else -> Unit
            }
        }
        if (status == PlantingStatus.PLANT_NOW) {
            actions += "Mulai tanam dalam 1–3 hari ke depan selagi kondisi ideal."
            actions += "Gunakan benih bermutu dan tanam serempak agar pertumbuhan seragam."
            actions += "Pantau kelembapan tanah setelah tanam melalui aplikasi."
        } else {
            actions += "Pantau pembaruan rekomendasi secara berkala di aplikasi."
        }
        return actions
    }
}
