package com.rayy.gemoy

import com.rayy.gemoy.data.GeoMath
import com.rayy.gemoy.data.LatLng
import org.junit.Assert.assertEquals
import org.junit.Test

class GeoMathTest {
    // 100 m dalam derajat di khatulistiwa
    private val d = 100.0 / (6_371_000.0 * Math.PI / 180.0)

    private fun square(lat0: Double = 0.0, lng0: Double = 0.0) = listOf(
        LatLng(lat0, lng0), LatLng(lat0, lng0 + d), LatLng(lat0 + d, lng0 + d), LatLng(lat0 + d, lng0)
    )

    @Test
    fun area_ofHundredMeterSquare_isAboutOneHectare() {
        assertEquals(10_000.0, GeoMath.areaSquareMeters(square()), 100.0)
        assertEquals(1.0, GeoMath.toHectares(GeoMath.areaSquareMeters(square())), 0.01)
    }

    @Test
    fun area_atJavaLatitude_accountsForLongitudeShrink() {
        // Di lintang ~-7°, 100 m bujur lebih banyak derajatnya; dengan d yang sama luas jadi ~ cos(7°) lebih kecil.
        val area = GeoMath.areaSquareMeters(square(lat0 = -7.0, lng0 = 110.0))
        assertEquals(10_000.0 * Math.cos(Math.toRadians(-7.0)), area, 150.0)
    }

    @Test
    fun area_isIndependentOfPointOrder() {
        assertEquals(
            GeoMath.areaSquareMeters(square()),
            GeoMath.areaSquareMeters(square().reversed()),
            1e-6
        )
    }

    @Test
    fun area_lessThanThreePoints_isZero() {
        assertEquals(0.0, GeoMath.areaSquareMeters(square().take(2)), 0.0)
    }

    @Test
    fun perimeter_ofHundredMeterSquare_isAboutFourHundred() {
        assertEquals(400.0, GeoMath.perimeterMeters(square()), 4.0)
    }
}
