package com.rayy.gemoy.ui.screens

import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.graphics.drawable.Drawable
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.rayy.gemoy.R
import com.rayy.gemoy.data.FieldLocationStore
import com.rayy.gemoy.data.FieldMarker
import com.rayy.gemoy.data.FieldPlot
import com.rayy.gemoy.data.FieldRepository
import com.rayy.gemoy.data.LatLng
import com.rayy.gemoy.data.MarkerType
import com.rayy.gemoy.ui.GemoyUiState
import com.rayy.gemoy.ui.components.GemoyCard
import com.rayy.gemoy.ui.components.ScreenHeader
import com.rayy.gemoy.ui.components.SectionTitle
import com.rayy.gemoy.ui.components.StatusBadge
import com.rayy.gemoy.ui.components.color
import com.rayy.gemoy.ui.components.container
import com.rayy.gemoy.ui.components.iconRes
import com.rayy.gemoy.ui.formatArea
import com.rayy.gemoy.ui.formatLength
import com.rayy.gemoy.ui.formatNumber
import com.rayy.gemoy.ui.hasLocationPermission
import com.rayy.gemoy.ui.openDirections
import com.rayy.gemoy.ui.openInMaps
import com.rayy.gemoy.ui.requestCurrentLocation
import com.rayy.gemoy.data.GeoMath
import com.rayy.gemoy.ui.theme.Accent
import com.rayy.gemoy.ui.theme.AccentContainer
import com.rayy.gemoy.ui.theme.AccentDark
import com.rayy.gemoy.ui.theme.Danger
import com.rayy.gemoy.ui.theme.DangerText
import com.rayy.gemoy.ui.theme.Ink600
import com.rayy.gemoy.ui.theme.Ink900
import com.rayy.gemoy.ui.theme.Outline
import com.rayy.gemoy.ui.theme.SoftBlue400
import com.rayy.gemoy.ui.theme.SoftBlue700
import com.rayy.gemoy.ui.theme.Warning
import com.rayy.gemoy.ui.theme.White
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline
import java.io.File

private const val FIELD_NAME = "Lahan Jagung Blok A"
private const val DEFAULT_ZOOM = 16.0

private enum class MapMode(val label: String) {
    VIEW("Lihat"),
    MARK("Tandai Titik"),
    DRAW("Batas Lahan")
}

private class FocusRequest(val points: List<LatLng>, val nonce: Long)
private class DeleteRequest(val title: String, val action: () -> Unit)

private fun MarkerType.tint(): Color = when (this) {
    MarkerType.SENSOR -> SoftBlue700
    MarkerType.WATER -> SoftBlue400
    MarkerType.SHELTER -> Warning
    MarkerType.PROBLEM -> Danger
    MarkerType.NOTE -> Ink600
}

@Composable
fun MapScreen(state: GemoyUiState, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var location by remember { mutableStateOf(FieldLocationStore.load(context)) }
    var message by remember { mutableStateOf<String?>(null) }
    var locating by remember { mutableStateOf(false) }
    var mapView by remember { mutableStateOf<MapView?>(null) }

    var mode by remember { mutableStateOf(MapMode.VIEW) }
    val plots = remember { mutableStateListOf<FieldPlot>().apply { addAll(FieldRepository.loadPlots(context)) } }
    val markers = remember { mutableStateListOf<FieldMarker>().apply { addAll(FieldRepository.loadMarkers(context)) } }
    val draft = remember { mutableStateListOf<LatLng>() }
    var pendingMarkerPoint by remember { mutableStateOf<LatLng?>(null) }
    var savingPlot by remember { mutableStateOf(false) }
    var deleteRequest by remember { mutableStateOf<DeleteRequest?>(null) }
    var focus by remember { mutableStateOf<FocusRequest?>(null) }
    val handledFocus = remember { longArrayOf(-1L) }

    fun locateMe() {
        locating = true
        message = null
        requestCurrentLocation(context) { found ->
            locating = false
            if (found == null) {
                message = "Posisi belum tersedia. Pastikan GPS aktif lalu coba lagi."
            } else {
                location = FieldLocationStore.save(context, found.latitude, found.longitude)
                message = "Lokasi lahan diperbarui ke posisi Anda saat ini."
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.any { it }) locateMe()
        else message = "Izin lokasi ditolak. Aktifkan lewat Pengaturan untuk memakai fitur ini."
    }

    // Ketukan peta ditangani sesuai mode aktif. Dibaca saat ketukan terjadi, bukan saat dibuat.
    val currentMode by rememberUpdatedState(mode)
    val eventsOverlay = remember {
        MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                if (p == null) return false
                val point = LatLng(p.latitude, p.longitude)
                return when (currentMode) {
                    MapMode.DRAW -> { draft.add(point); true }
                    MapMode.MARK -> { pendingMarkerPoint = point; true }
                    MapMode.VIEW -> false
                }
            }

            override fun longPressHelper(p: GeoPoint?): Boolean = false
        })
    }

    // MapView perlu tahu siklus hidup layar agar hemat baterai saat di latar belakang.
    val lifecycleOwner = remember(context) {
        generateSequence(context) { (it as? ContextWrapper)?.baseContext }
            .filterIsInstance<LifecycleOwner>()
            .firstOrNull()
    }
    DisposableEffect(lifecycleOwner, mapView) {
        val owner = lifecycleOwner
        val map = mapView
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> map?.onResume()
                Lifecycle.Event.ON_PAUSE -> map?.onPause()
                else -> Unit
            }
        }
        if (owner != null && map != null) owner.lifecycle.addObserver(observer)
        onDispose {
            owner?.lifecycle?.removeObserver(observer)
            map?.onPause()
        }
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenHeader(
            "Peta Lahan",
            "Tandai titik penting, gambar batas lahan, dan hitung luasnya."
        )

        // ---------- Peta ----------
        Box(
            Modifier
                .fillMaxWidth()
                .height(360.dp)
                .clip(RoundedCornerShape(20.dp))
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    configureOsm(ctx)
                    MapView(ctx).apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        minZoomLevel = 4.0
                        controller.setZoom(DEFAULT_ZOOM)
                        overlays.add(CopyrightOverlay(ctx)) // atribusi OpenStreetMap
                        // Cegah ScrollView induk merebut gestur geser/zoom peta.
                        setOnTouchListener { v, ev ->
                            when (ev.actionMasked) {
                                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                                    v.parent?.requestDisallowInterceptTouchEvent(true)
                                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                                    v.parent?.requestDisallowInterceptTouchEvent(false)
                            }
                            false
                        }
                        mapView = this
                    }
                },
                update = { map ->
                    val ctx = map.context
                    map.overlays.removeAll { it is Marker || it is Polygon || it is Polyline }

                    // Petak lahan tersimpan
                    plots.forEach { plot ->
                        if (plot.points.size >= 3) {
                            map.overlays.add(polygonOf(map, plot.points, Accent, 0x33))
                        }
                    }
                    // Draft batas yang sedang digambar
                    if (draft.size >= 3) {
                        map.overlays.add(polygonOf(map, draft.toList(), SoftBlue700, 0x22))
                    } else if (draft.size == 2) {
                        map.overlays.add(Polyline(map).apply {
                            setPoints(draft.map { GeoPoint(it.lat, it.lng) })
                            outlinePaint.color = SoftBlue700.toArgb()
                            outlinePaint.strokeWidth = 6f
                        })
                    }
                    draft.forEach { v ->
                        map.overlays.add(Marker(map).apply {
                            position = GeoPoint(v.lat, v.lng)
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                            icon = tintedIcon(ctx, R.drawable.ic_dot, SoftBlue700)
                        })
                    }
                    // Titik penanda
                    markers.forEach { m ->
                        map.overlays.add(Marker(map).apply {
                            position = GeoPoint(m.point.lat, m.point.lng)
                            title = m.label
                            snippet = m.type.label
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            icon = tintedIcon(ctx, R.drawable.ic_pin, m.type.tint())
                        })
                    }
                    // Titik pusat lahan
                    val center = GeoPoint(location.lat, location.lng)
                    map.overlays.add(Marker(map).apply {
                        position = center
                        title = FIELD_NAME
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    })
                    if (map.tag != location) {
                        map.controller.setCenter(center)
                        map.tag = location
                    }

                    // Zoom ke petak / titik yang dipilih dari daftar
                    val f = focus
                    if (f != null && handledFocus[0] != f.nonce) {
                        handledFocus[0] = f.nonce
                        val geo = f.points.map { GeoPoint(it.lat, it.lng) }
                        if (geo.size == 1) {
                            map.controller.setZoom(18.0)
                            map.controller.setCenter(geo.first())
                        } else {
                            val box = BoundingBox.fromGeoPoints(geo).increaseByScale(1.4f)
                            map.post { map.zoomToBoundingBox(box, true) }
                        }
                    }

                    // Penangkap ketukan harus paling atas agar tidak "dimakan" poligon/penanda.
                    map.overlays.remove(eventsOverlay)
                    map.overlays.add(eventsOverlay)
                    map.invalidate()
                }
            )

            state.assessment?.let { assessment ->
                StatusBadge(
                    text = assessment.status.label,
                    color = assessment.status.color(),
                    container = assessment.status.container(),
                    icon = assessment.status.iconRes(),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                )
            }
        }

        // ---------- Mode ----------
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MapMode.entries.forEach { m ->
                FilterChip(
                    selected = mode == m,
                    onClick = { mode = m; message = null },
                    label = { Text(m.label, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AccentContainer,
                        selectedLabelColor = AccentDark
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        when (mode) {
            MapMode.VIEW -> Unit
            MapMode.MARK -> GemoyCard {
                Text("Mode Tandai Titik", style = MaterialTheme.typography.titleMedium, color = Ink900)
                Text(
                    "Ketuk lokasi di peta untuk menandai sensor, sumber air, atau titik masalah.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink600
                )
            }
            MapMode.DRAW -> GemoyCard {
                Text("Mode Batas Lahan", style = MaterialTheme.typography.titleMedium, color = Ink900)
                Text(
                    "Ketuk peta di tiap sudut lahan (minimal 3 titik). Sudut = ${draft.size} titik.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink600
                )
                if (draft.size >= 3) {
                    val area = GeoMath.areaSquareMeters(draft.toList())
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Luas ${formatArea(area)} • Keliling ${formatLength(GeoMath.perimeterMeters(draft.toList()))}",
                        style = MaterialTheme.typography.labelLarge,
                        color = AccentDark
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { if (draft.isNotEmpty()) draft.removeAt(draft.lastIndex) },
                        enabled = draft.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, Outline)
                    ) { Text("Urungkan", maxLines = 1) }
                    OutlinedButton(
                        onClick = { draft.clear() },
                        enabled = draft.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, Outline)
                    ) { Text("Hapus", maxLines = 1) }
                    Button(
                        onClick = { savingPlot = true },
                        enabled = draft.size >= 3,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Accent)
                    ) { Text("Simpan", maxLines = 1) }
                }
            }
        }

        message?.let {
            Text(it, style = MaterialTheme.typography.labelMedium, color = SoftBlue700)
        }

        // ---------- Daftar petak lahan ----------
        SectionTitle("Petak Lahan (${plots.size})")
        if (plots.isEmpty()) {
            Text(
                "Belum ada petak. Pilih \"Batas Lahan\" lalu ketuk sudut-sudut lahan di peta.",
                style = MaterialTheme.typography.bodyMedium,
                color = Ink600
            )
        } else {
            val total = plots.sumOf { it.areaSquareMeters }
            Text(
                "Total luas terpetakan: ${formatArea(total)}",
                style = MaterialTheme.typography.labelLarge,
                color = AccentDark
            )
            plots.forEach { plot ->
                GemoyCard(container = White) {
                    Text(plot.name, style = MaterialTheme.typography.titleMedium, color = Ink900)
                    Text(
                        "Luas ${formatArea(plot.areaSquareMeters)} • Keliling ${formatLength(plot.perimeterMeters)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Ink600
                    )
                    Row {
                        TextButton(onClick = { focus = FocusRequest(plot.points, System.nanoTime()) }) {
                            Text("Tampilkan")
                        }
                        TextButton(onClick = {
                            val c = LatLng(plot.points.map { it.lat }.average(), plot.points.map { it.lng }.average())
                            if (!openInMaps(context, c.lat, c.lng, plot.name)) {
                                message = "Tidak ada aplikasi peta atau browser untuk membuka lokasi."
                            }
                        }) { Text("Google Maps") }
                        TextButton(onClick = {
                            deleteRequest = DeleteRequest("Hapus petak \"${plot.name}\"?") {
                                plots.remove(plot)
                                FieldRepository.savePlots(context, plots.toList())
                            }
                        }) { Text("Hapus", color = DangerText) }
                    }
                }
            }
        }

        // ---------- Daftar titik ----------
        SectionTitle("Titik Tertanda (${markers.size})")
        if (markers.isEmpty()) {
            Text(
                "Belum ada titik. Pilih \"Tandai Titik\" lalu ketuk lokasi di peta.",
                style = MaterialTheme.typography.bodyMedium,
                color = Ink600
            )
        } else {
            markers.forEach { m ->
                GemoyCard(container = White) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painterResource(R.drawable.ic_pin),
                            contentDescription = null,
                            tint = m.type.tint(),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(m.label, style = MaterialTheme.typography.titleMedium, color = Ink900)
                            Text(
                                "${m.type.label} • ${formatNumber(m.point.lat, 5)}, ${formatNumber(m.point.lng, 5)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Ink600
                            )
                        }
                    }
                    Row {
                        TextButton(onClick = { focus = FocusRequest(listOf(m.point), System.nanoTime()) }) {
                            Text("Tampilkan")
                        }
                        TextButton(onClick = {
                            if (!openInMaps(context, m.point.lat, m.point.lng, m.label)) {
                                message = "Tidak ada aplikasi peta atau browser untuk membuka lokasi."
                            }
                        }) { Text("Google Maps") }
                        TextButton(onClick = {
                            deleteRequest = DeleteRequest("Hapus titik \"${m.label}\"?") {
                                markers.remove(m)
                                FieldRepository.saveMarkers(context, markers.toList())
                            }
                        }) { Text("Hapus", color = DangerText) }
                    }
                }
            }
        }

        // ---------- Lokasi pusat lahan & Google Maps ----------
        SectionTitle("Lokasi Lahan")
        GemoyCard {
            Text(FIELD_NAME, style = MaterialTheme.typography.titleMedium, color = Ink900)
            Spacer(Modifier.height(4.dp))
            Text(
                "${formatNumber(location.lat, 5)}, ${formatNumber(location.lng, 5)}",
                style = MaterialTheme.typography.bodyMedium,
                color = Ink600
            )
            Text(
                if (location.isCustom) "Lokasi sesuai pengaturan Anda."
                else "Lokasi awal (contoh). Tekan \"Lokasi Saya\" saat berada di lahan untuk mengaturnya.",
                style = MaterialTheme.typography.labelMedium,
                color = Ink600
            )
        }

        Button(
            onClick = {
                if (!openInMaps(context, location.lat, location.lng, FIELD_NAME)) {
                    message = "Tidak ada aplikasi peta atau browser untuk membuka lokasi."
                }
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent)
        ) {
            MapButtonContent(R.drawable.ic_map, "Buka di Google Maps", White)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = {
                    if (!openDirections(context, location.lat, location.lng)) {
                        message = "Tidak ada aplikasi peta atau browser untuk membuka rute."
                    }
                },
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Outline)
            ) {
                MapButtonContent(R.drawable.ic_directions, "Rute", SoftBlue700)
            }
            OutlinedButton(
                onClick = {
                    if (hasLocationPermission(context)) locateMe()
                    else permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                },
                enabled = !locating,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Outline)
            ) {
                MapButtonContent(
                    R.drawable.ic_my_location,
                    if (locating) "Mencari…" else "Lokasi Saya",
                    SoftBlue700
                )
            }
        }

        Text(
            "Peta © kontributor OpenStreetMap. Perlu internet untuk memuat peta. Luas dihitung dari titik yang Anda ketuk, sehingga akurasinya bergantung pada ketepatan titik.",
            style = MaterialTheme.typography.labelSmall,
            color = Ink600
        )
    }

    // ---------- Dialog ----------
    if (savingPlot) {
        var name by remember { mutableStateOf("Petak ${plots.size + 1}") }
        AlertDialog(
            onDismissRequest = { savingPlot = false },
            title = { Text("Simpan Petak Lahan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(40) },
                        singleLine = true,
                        label = { Text("Nama petak") }
                    )
                    Text(
                        "Luas ${formatArea(GeoMath.areaSquareMeters(draft.toList()))}",
                        style = MaterialTheme.typography.labelLarge,
                        color = AccentDark
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    plots.add(
                        FieldPlot(
                            id = System.currentTimeMillis(),
                            name = name.trim().ifEmpty { "Petak ${plots.size + 1}" },
                            points = draft.toList()
                        )
                    )
                    FieldRepository.savePlots(context, plots.toList())
                    draft.clear()
                    savingPlot = false
                    mode = MapMode.VIEW
                    message = "Petak lahan disimpan."
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { savingPlot = false }) { Text("Batal") } }
        )
    }

    pendingMarkerPoint?.let { point ->
        var label by remember(point) { mutableStateOf("") }
        var type by remember(point) { mutableStateOf(MarkerType.SENSOR) }
        AlertDialog(
            onDismissRequest = { pendingMarkerPoint = null },
            title = { Text("Tandai Titik") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MarkerType.entries.forEach { t ->
                            FilterChip(
                                selected = type == t,
                                onClick = { type = t },
                                label = { Text(t.label, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentContainer,
                                    selectedLabelColor = AccentDark
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it.take(40) },
                        singleLine = true,
                        label = { Text("Nama / catatan") }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    markers.add(
                        FieldMarker(
                            id = System.currentTimeMillis(),
                            type = type,
                            label = label.trim().ifEmpty { type.label },
                            point = point
                        )
                    )
                    FieldRepository.saveMarkers(context, markers.toList())
                    pendingMarkerPoint = null
                    message = "Titik ditandai."
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { pendingMarkerPoint = null }) { Text("Batal") } }
        )
    }

    deleteRequest?.let { req ->
        AlertDialog(
            onDismissRequest = { deleteRequest = null },
            title = { Text(req.title) },
            text = { Text("Data ini akan dihapus dari perangkat dan tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(onClick = {
                    req.action()
                    deleteRequest = null
                }) { Text("Hapus", color = DangerText) }
            },
            dismissButton = { TextButton(onClick = { deleteRequest = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun MapButtonContent(icon: Int, text: String, tint: Color) {
    Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
    Spacer(Modifier.width(8.dp))
    Text(text, style = MaterialTheme.typography.labelLarge, color = tint, maxLines = 1)
}

private fun polygonOf(map: MapView, points: List<LatLng>, color: Color, fillAlpha: Int): Polygon =
    Polygon(map).apply {
        setPoints(points.map { GeoPoint(it.lat, it.lng) })
        fillPaint.color = (color.copy(alpha = fillAlpha / 255f)).toArgb()
        outlinePaint.color = color.toArgb()
        outlinePaint.strokeWidth = 5f
    }

private fun tintedIcon(ctx: Context, res: Int, color: Color): Drawable? =
    ContextCompat.getDrawable(ctx, res)?.mutate()?.also { it.setTint(color.toArgb()) }

/** Konfigurasi osmdroid: user-agent wajib, cache di folder cache aplikasi (tanpa izin penyimpanan). */
private fun configureOsm(ctx: Context) {
    val cfg = Configuration.getInstance()
    cfg.load(ctx, ctx.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
    cfg.userAgentValue = ctx.packageName
    val base = File(ctx.cacheDir, "osmdroid")
    cfg.osmdroidBasePath = base
    cfg.osmdroidTileCache = File(base, "tiles")
}
