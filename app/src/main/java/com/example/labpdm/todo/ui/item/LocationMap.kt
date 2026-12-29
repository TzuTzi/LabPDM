package com.example.labpdm.todo.ui.item

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import java.io.File

private fun initOsmdroid(context: Context) {
    val config = Configuration.getInstance()
    // OpenStreetMap asks apps to say who they are
    config.userAgentValue = context.packageName
    // the cache dir needs no storage permission
    val base = File(context.cacheDir, "osmdroid")
    config.osmdroidBasePath = base
    config.osmdroidTileCache = File(base, "tiles")
}

// An OpenStreetMap map with a marker at the given place. If onPick is given, tapping the map
// calls it with the tapped place; otherwise the map only shows the marker.
@Composable
fun LocationMap(
    latitude: Double?,
    longitude: Double?,
    modifier: Modifier = Modifier,
    onPick: ((Double, Double) -> Unit)? = null,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember {
        initOsmdroid(context)
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(3.0)
        }
    }
    // the place the map was last moved to, so a tap does not also move the map
    val centered = remember { arrayOfNulls<GeoPoint>(1) }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { map ->
            map.overlays.clear()
            if (onPick != null) {
                map.overlays.add(MapEventsOverlay(object : MapEventsReceiver {
                    override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                        centered[0] = GeoPoint(p.latitude, p.longitude)
                        onPick(p.latitude, p.longitude)
                        return true
                    }

                    override fun longPressHelper(p: GeoPoint) = false
                }))
            }
            if (latitude != null && longitude != null) {
                val point = GeoPoint(latitude, longitude)
                map.overlays.add(Marker(map).apply {
                    position = point
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                })
                val last = centered[0]
                if (last == null || last.latitude != latitude || last.longitude != longitude) {
                    if (last == null) map.controller.setZoom(15.0)
                    map.controller.setCenter(point)
                    centered[0] = point
                }
            }
            map.invalidate()
        }
    )
}
