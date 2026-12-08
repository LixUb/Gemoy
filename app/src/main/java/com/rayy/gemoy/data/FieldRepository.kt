package com.rayy.gemoy.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Penyimpanan lokal (SharedPreferences, JSON) untuk petak lahan dan titik penanda. */
object FieldRepository {
    private const val PREFS = "gemoy_prefs"
    private const val KEY_PLOTS = "plots_json"
    private const val KEY_MARKERS = "markers_json"

    fun loadPlots(context: Context): List<FieldPlot> = runCatching {
        val arr = JSONArray(prefs(context).getString(KEY_PLOTS, "[]"))
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val pts = o.getJSONArray("points")
            FieldPlot(
                id = o.getLong("id"),
                name = o.getString("name"),
                points = (0 until pts.length()).map { j ->
                    val p = pts.getJSONArray(j)
                    LatLng(p.getDouble(0), p.getDouble(1))
                }
            )
        }
    }.getOrDefault(emptyList())

    fun savePlots(context: Context, plots: List<FieldPlot>) {
        val arr = JSONArray()
        plots.forEach { plot ->
            arr.put(
                JSONObject()
                    .put("id", plot.id)
                    .put("name", plot.name)
                    .put("points", JSONArray().also { pts ->
                        plot.points.forEach { pts.put(JSONArray().put(it.lat).put(it.lng)) }
                    })
            )
        }
        prefs(context).edit().putString(KEY_PLOTS, arr.toString()).apply()
    }

    fun loadMarkers(context: Context): List<FieldMarker> = runCatching {
        val arr = JSONArray(prefs(context).getString(KEY_MARKERS, "[]"))
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            FieldMarker(
                id = o.getLong("id"),
                type = runCatching { MarkerType.valueOf(o.getString("type")) }.getOrDefault(MarkerType.NOTE),
                label = o.getString("label"),
                point = LatLng(o.getDouble("lat"), o.getDouble("lng"))
            )
        }
    }.getOrDefault(emptyList())

    fun saveMarkers(context: Context, markers: List<FieldMarker>) {
        val arr = JSONArray()
        markers.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("type", it.type.name)
                    .put("label", it.label)
                    .put("lat", it.point.lat)
                    .put("lng", it.point.lng)
            )
        }
        prefs(context).edit().putString(KEY_MARKERS, arr.toString()).apply()
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
