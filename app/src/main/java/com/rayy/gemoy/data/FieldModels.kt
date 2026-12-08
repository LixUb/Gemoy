package com.rayy.gemoy.data

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class LatLng(val lat: Double, val lng: Double)

/** Batas satu petak lahan (poligon) yang digambar petani di peta. */
data class FieldPlot(val id: Long, val name: String, val points: List<LatLng>) {
    val areaSquareMeters: Double get() = GeoMath.areaSquareMeters(points)
    val perimeterMeters: Double get() = GeoMath.perimeterMeters(points)
}

enum class MarkerType(val label: String) {
    SENSOR("Node Sensor"),
    WATER("Sumber Air"),
    SHELTER("Gubuk / Bangunan"),
    PROBLEM("Titik Masalah"),
    NOTE("Catatan")
}

/** Titik yang ditandai di lahan (sensor, sumber air, masalah, dll.). */
data class FieldMarker(val id: Long, val type: MarkerType, val label: String, val point: LatLng)

/** Perhitungan geometri sederhana untuk lahan kecil (proyeksi lokal, akurat untuk skala ratusan meter - beberapa km). */
object GeoMath {
    private const val EARTH_RADIUS_M = 6_371_000.0
    const val SQUARE_METERS_PER_HECTARE = 10_000.0

    /** Luas poligon (m²) dengan proyeksi equirectangular lokal + rumus shoelace. 0 bila < 3 titik. */
    fun areaSquareMeters(points: List<LatLng>): Double {
        if (points.size < 3) return 0.0
        val lat0 = points.map { it.lat }.average()
        val lng0 = points.map { it.lng }.average()
        val cosLat0 = cos(Math.toRadians(lat0))
        val xs = points.map { Math.toRadians(it.lng - lng0) * cosLat0 * EARTH_RADIUS_M }
        val ys = points.map { Math.toRadians(it.lat - lat0) * EARTH_RADIUS_M }
        var sum = 0.0
        for (i in points.indices) {
            val j = (i + 1) % points.size
            sum += xs[i] * ys[j] - xs[j] * ys[i]
        }
        return abs(sum) / 2.0
    }

    /** Keliling poligon tertutup (m); untuk 2 titik = jarak lurus. */
    fun perimeterMeters(points: List<LatLng>): Double {
        if (points.size < 2) return 0.0
        var total = 0.0
        for (i in 0 until points.size - 1) total += distanceMeters(points[i], points[i + 1])
        if (points.size >= 3) total += distanceMeters(points.last(), points.first())
        return total
    }

    fun distanceMeters(a: LatLng, b: LatLng): Double {
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLng = Math.toRadians(b.lng - a.lng)
        val h = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) * sin(dLng / 2) * sin(dLng / 2)
        return 2 * EARTH_RADIUS_M * atan2(sqrt(h), sqrt(1 - h))
    }

    fun toHectares(squareMeters: Double): Double = squareMeters / SQUARE_METERS_PER_HECTARE
}
