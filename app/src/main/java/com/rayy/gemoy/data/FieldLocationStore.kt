package com.rayy.gemoy.data

import android.content.Context

/** Koordinat lahan. [isCustom] = true bila sudah diatur petani (bukan nilai bawaan). */
data class FieldLocation(val lat: Double, val lng: Double, val isCustom: Boolean)

/**
 * Menyimpan lokasi lahan di perangkat (SharedPreferences).
 * Nilai bawaan hanyalah titik awal (Semarang); petani mengaturnya ke posisi lahan sebenarnya
 * lewat tombol "Lokasi Saya" di tab Peta.
 */
object FieldLocationStore {
    private const val PREFS = "gemoy_prefs"
    private const val KEY_LAT = "field_lat"
    private const val KEY_LNG = "field_lng"

    private const val DEFAULT_LAT = -6.9932
    private const val DEFAULT_LNG = 110.4203

    fun load(context: Context): FieldLocation {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return if (prefs.contains(KEY_LAT) && prefs.contains(KEY_LNG)) {
            FieldLocation(
                prefs.getString(KEY_LAT, null)?.toDoubleOrNull() ?: DEFAULT_LAT,
                prefs.getString(KEY_LNG, null)?.toDoubleOrNull() ?: DEFAULT_LNG,
                isCustom = true
            )
        } else {
            FieldLocation(DEFAULT_LAT, DEFAULT_LNG, isCustom = false)
        }
    }

    fun save(context: Context, lat: Double, lng: Double): FieldLocation {
        // Disimpan sebagai String agar presisi Double tidak hilang.
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_LAT, lat.toString())
            .putString(KEY_LNG, lng.toString())
            .apply()
        return FieldLocation(lat, lng, isCustom = true)
    }
}
