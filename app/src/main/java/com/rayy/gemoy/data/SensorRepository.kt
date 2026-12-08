package com.rayy.gemoy.data

import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Sumber data sensor.
 *
 * Untuk produk nyata, buat implementasi baru (mis. `RemoteSensorRepository`) yang mengambil data
 * dari server / database tempat IoT node mengirim data (REST API, Firebase, MQTT bridge, dll.),
 * lalu cukup ganti instance di [com.rayy.gemoy.ui.GemoyViewModel]. UI dan mesin analisis tidak berubah.
 */
interface SensorRepository {
    suspend fun fetchSnapshot(scenario: Scenario): SensorSnapshot
}

/** Simulasi data sensor + prakiraan cuaca untuk keperluan MVP / demo. */
class FakeSensorRepository : SensorRepository {

    override suspend fun fetchSnapshot(scenario: Scenario): SensorSnapshot {
        delay(600) // simulasi latensi jaringan

        val now = System.currentTimeMillis()
        val rnd = Random(now / 60_000L) // nilai berubah pelan tiap menit
        val cal = Calendar.getInstance()

        val hourly = (23 downTo 0).map { back ->
            val t = now - back * HOUR
            cal.timeInMillis = t
            val hour = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0

            val soilDrift = (scenario.targetSoil - scenario.soil) * 0.08 * (back / 23.0)
            HourlyPoint(
                timeMillis = t,
                soilMoisture = (scenario.soil - soilDrift + rnd.nextDouble(-0.6, 0.6)).coerceIn(0.0, 100.0),
                airTemp = scenario.air + 1.5 * sin(2 * PI * (hour - 9) / 24) + rnd.nextDouble(-0.3, 0.3),
                soilTemp = scenario.soilTemp + 1.0 * sin(2 * PI * (hour - 11) / 24) + rnd.nextDouble(-0.2, 0.2)
            )
        }

        val rain7d = (scenario.rain + rnd.nextDouble(-1.0, 1.0)).coerceAtLeast(0.0)
        val weights = List(7) { rnd.nextDouble(0.2, 1.0) }
        val dailyRain = weights.map { it / weights.sum() * rain7d }

        val last = hourly.last()
        val current = Conditions(
            soilMoisture = last.soilMoisture,
            airTemp = last.airTemp,
            soilTemp = last.soilTemp,
            rainfall7d = rain7d
        )

        val forecast = (1..7).map { d ->
            val t = d / 7.0
            val e = t * t // perubahan makin cepat di hari-hari berikutnya
            ForecastDay(
                dayOffset = d,
                timeMillis = now + d * DAY,
                conditions = Conditions(
                    soilMoisture = lerp(scenario.soil, scenario.targetSoil, e) + rnd.nextDouble(-1.0, 1.0),
                    airTemp = lerp(scenario.air, scenario.targetAir, e) + rnd.nextDouble(-0.4, 0.4),
                    soilTemp = lerp(scenario.soilTemp, scenario.targetSoilTemp, e) + rnd.nextDouble(-0.3, 0.3),
                    rainfall7d = (lerp(scenario.rain, scenario.targetRain, e) + rnd.nextDouble(-1.5, 1.5))
                        .coerceAtLeast(0.0)
                )
            )
        }

        return SensorSnapshot(now, current, hourly, dailyRain, forecast)
    }

    private fun lerp(a: Double, b: Double, t: Double) = a + (b - a) * t

    private companion object {
        const val HOUR = 3_600_000L
        const val DAY = 86_400_000L
    }
}
