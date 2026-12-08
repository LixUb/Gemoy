package com.rayy.gemoy.data

/**
 * Profil agronomi jagung untuk tiap parameter lingkungan.
 *
 * Fungsi keanggotaan trapesium:
 *   <= min atau >= max  -> skor 0
 *   min..optLow         -> naik linear
 *   optLow..optHigh     -> skor 100 (rentang ideal)
 *   optHigh..max        -> turun linear
 *
 * CATATAN: angka ini adalah nilai awal (baseline) untuk MVP dan perlu dikalibrasi
 * bersama ahli agronomi / penyuluh pertanian setempat.
 */
enum class SensorType(
    val label: String,
    val shortLabel: String,
    val unit: String,
    val min: Double,
    val optLow: Double,
    val optHigh: Double,
    val max: Double,
    val weight: Double
) {
    SOIL_MOISTURE("Kelembapan Tanah", "Kelembapan", "%", 20.0, 55.0, 80.0, 95.0, 0.30),
    AIR_TEMP("Suhu Udara", "Suhu Udara", "°C", 15.0, 24.0, 32.0, 40.0, 0.20),
    SOIL_TEMP("Suhu Tanah", "Suhu Tanah", "°C", 12.0, 20.0, 30.0, 38.0, 0.25),
    RAINFALL("Curah Hujan 7 Hari", "Curah Hujan", "mm", 2.0, 20.0, 80.0, 160.0, 0.25)
}

/** Kondisi lingkungan pada satu waktu (hasil pembacaan sensor atau prakiraan). */
data class Conditions(
    val soilMoisture: Double,
    val airTemp: Double,
    val soilTemp: Double,
    val rainfall7d: Double
) {
    fun valueOf(type: SensorType): Double = when (type) {
        SensorType.SOIL_MOISTURE -> soilMoisture
        SensorType.AIR_TEMP -> airTemp
        SensorType.SOIL_TEMP -> soilTemp
        SensorType.RAINFALL -> rainfall7d
    }
}

/** Satu titik data per jam untuk grafik tren 24 jam. */
data class HourlyPoint(
    val timeMillis: Long,
    val soilMoisture: Double,
    val airTemp: Double,
    val soilTemp: Double
)

/** Prakiraan kondisi lahan untuk hari ke-[dayOffset] dari sekarang. */
data class ForecastDay(
    val dayOffset: Int,
    val timeMillis: Long,
    val conditions: Conditions
)

/** Paket data lengkap yang dikirim IoT node / server ke aplikasi. */
data class SensorSnapshot(
    val timestamp: Long,
    val current: Conditions,
    val hourly: List<HourlyPoint>,
    /** Curah hujan harian (mm) 7 hari terakhir, urut dari terlama ke terbaru. */
    val dailyRain: List<Double>,
    val forecast: List<ForecastDay>
) {
    /** Deret data untuk grafik. Curah hujan = 7 titik harian, lainnya = 24 titik per jam. */
    fun series(type: SensorType): List<Double> = when (type) {
        SensorType.SOIL_MOISTURE -> hourly.map { it.soilMoisture }
        SensorType.AIR_TEMP -> hourly.map { it.airTemp }
        SensorType.SOIL_TEMP -> hourly.map { it.soilTemp }
        SensorType.RAINFALL -> dailyRain
    }
}

/** Skenario simulasi sensor untuk demo MVP. */
enum class Scenario(
    val label: String,
    val description: String,
    val soil: Double,
    val air: Double,
    val soilTemp: Double,
    val rain: Double,
    val targetSoil: Double,
    val targetAir: Double,
    val targetSoilTemp: Double,
    val targetRain: Double
) {
    TRANSITION(
        "Menjelang Musim Hujan",
        "Lahan masih kering, kondisi membaik dalam beberapa hari.",
        36.0, 34.0, 32.0, 11.0,
        66.0, 28.0, 27.0, 48.0
    ),
    IDEAL(
        "Kondisi Ideal",
        "Seluruh parameter berada pada rentang ideal tanam.",
        68.0, 28.0, 26.0, 45.0,
        66.0, 28.0, 26.0, 42.0
    ),
    DRY(
        "Kemarau / Terlalu Kering",
        "Tanah kering dan panas, belum ada tanda hujan.",
        28.0, 35.0, 33.0, 6.0,
        26.0, 35.0, 34.0, 4.0
    ),
    WET(
        "Terlalu Basah",
        "Curah hujan tinggi, lahan rawan tergenang.",
        92.0, 25.0, 23.0, 190.0,
        88.0, 25.0, 23.0, 160.0
    )
}
