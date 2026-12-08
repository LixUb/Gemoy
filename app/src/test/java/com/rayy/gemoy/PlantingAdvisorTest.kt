package com.rayy.gemoy

import com.rayy.gemoy.ai.PlantingAdvisor
import com.rayy.gemoy.ai.PlantingStatus
import com.rayy.gemoy.ai.ForecastAssessment
import com.rayy.gemoy.data.Conditions
import com.rayy.gemoy.data.ForecastDay
import com.rayy.gemoy.data.SensorType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlantingAdvisorTest {

    @Test
    fun idealConditions_recommendPlantNow() {
        val result = PlantingAdvisor.assess(Conditions(68.0, 28.0, 26.0, 45.0))
        assertEquals(100, result.overallScore)
        assertEquals(PlantingStatus.PLANT_NOW, result.status)
    }

    @Test
    fun veryDrySoil_delaysPlanting() {
        val result = PlantingAdvisor.assess(Conditions(25.0, 28.0, 26.0, 45.0))
        assertEquals(PlantingStatus.DELAY, result.status)
    }

    @Test
    fun floodedField_delaysPlanting() {
        val result = PlantingAdvisor.assess(Conditions(94.0, 25.0, 23.0, 190.0))
        assertEquals(PlantingStatus.DELAY, result.status)
    }

    @Test
    fun membership_isOneInsideIdealRange_andZeroOutsideLimits() {
        val t = SensorType.SOIL_MOISTURE
        assertEquals(1.0, PlantingAdvisor.membership(70.0, t), 1e-9)
        assertEquals(0.0, PlantingAdvisor.membership(t.min, t), 1e-9)
        assertEquals(0.0, PlantingAdvisor.membership(t.max, t), 1e-9)
    }

    @Test
    fun weights_sumToOne() {
        assertEquals(1.0, SensorType.entries.sumOf { it.weight }, 1e-9)
    }

    @Test
    fun dryButImprovingField_isNotPlantNowYet() {
        val current = PlantingAdvisor.assess(Conditions(36.0, 34.0, 32.0, 11.0))
        assertTrue(current.status != PlantingStatus.PLANT_NOW)
    }

    @Test
    fun statusOf_weakestFactorBelow25_alwaysDelays() {
        assertEquals(PlantingStatus.DELAY, PlantingAdvisor.statusOf(95, 24))
    }

    @Test
    fun statusOf_thresholds() {
        assertEquals(PlantingStatus.PLANT_NOW, PlantingAdvisor.statusOf(75, 50))
        assertEquals(PlantingStatus.WAIT, PlantingAdvisor.statusOf(75, 49))
        assertEquals(PlantingStatus.WAIT, PlantingAdvisor.statusOf(55, 30))
        assertEquals(PlantingStatus.DELAY, PlantingAdvisor.statusOf(54, 30))
    }

    @Test
    fun planningWindow_pointsToFirstGoodForecastDay() {
        val current = PlantingAdvisor.assess(Conditions(36.0, 34.0, 32.0, 11.0))
        val ideal = Conditions(68.0, 28.0, 26.0, 45.0)
        val dry = Conditions(28.0, 35.0, 33.0, 6.0)
        val forecast = listOf(1 to dry, 2 to dry, 3 to ideal).map { (d, c) ->
            val day = ForecastDay(d, 0L, c)
            val a = PlantingAdvisor.assess(c)
            ForecastAssessment(day, a.overallScore, a.status)
        }
        val window = PlantingAdvisor.planningWindow(current, forecast)
        assertEquals(3, window.bestDay?.day?.dayOffset)
    }

    @Test
    fun planningWindow_noGoodDay_returnsNullBestDay() {
        val dry = Conditions(22.0, 38.0, 36.0, 3.0)
        val current = PlantingAdvisor.assess(dry)
        val forecast = (1..7).map { d ->
            val a = PlantingAdvisor.assess(dry)
            ForecastAssessment(ForecastDay(d, 0L, dry), a.overallScore, a.status)
        }
        assertEquals(null, PlantingAdvisor.planningWindow(current, forecast).bestDay)
    }

    @Test
    fun actions_forDrySoil_mentionIrrigation() {
        val result = PlantingAdvisor.assess(Conditions(30.0, 28.0, 26.0, 45.0))
        assertTrue(result.actions.any { it.contains("irigasi") })
    }
}
