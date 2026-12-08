package com.rayy.gemoy.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

private const val GOOGLE_MAPS_PACKAGE = "com.google.android.apps.maps"

/** Membuka titik lahan di aplikasi Google Maps (atau aplikasi peta lain / browser bila tidak ada). */
fun openInMaps(context: Context, lat: Double, lng: Double, label: String): Boolean {
    val geo = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})")
    return launchFirst(
        context,
        listOf(
            Intent(Intent.ACTION_VIEW, geo).setPackage(GOOGLE_MAPS_PACKAGE),
            Intent(Intent.ACTION_VIEW, geo),
            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lng"))
        )
    )
}

/** Membuka navigasi rute menuju lahan. */
fun openDirections(context: Context, lat: Double, lng: Double): Boolean {
    val nav = Uri.parse("google.navigation:q=$lat,$lng")
    return launchFirst(
        context,
        listOf(
            Intent(Intent.ACTION_VIEW, nav).setPackage(GOOGLE_MAPS_PACKAGE),
            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$lat,$lng"))
        )
    )
}

private fun launchFirst(context: Context, intents: List<Intent>): Boolean {
    for (intent in intents) {
        if (context !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
            return true
        } catch (_: ActivityNotFoundException) {
            // coba alternatif berikutnya
        }
    }
    return false
}
