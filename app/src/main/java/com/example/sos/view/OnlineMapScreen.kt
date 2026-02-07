package com.example.sos.view

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.modes.CameraMode
import org.maplibre.android.location.modes.RenderMode
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

@Composable
fun OnlineMapScreen(locationObject: Location?, modifier: Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCenteredOnce by remember { mutableStateOf(false) }
    var recenterRequested by remember { mutableStateOf(false) }
    var styleLoaded by remember { mutableStateOf(false) }


    val hasPermission = remember {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }


    val mapView = remember {
        MapView(context).apply {
            onCreate(null)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { owner, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { mapView },
        update = { view ->

            if (locationObject == null) return@AndroidView

            view.getMapAsync { map ->

                if (!styleLoaded) {
                    map.setStyle(
                        Style.Builder().fromJson(
                            """
                        {
                          "version": 8,
                          "sources": {
                            "osm": {
                              "type": "raster",
                              "tiles": [
                                "https://tile.openstreetmap.org/{z}/{x}/{y}.png"
                              ],
                              "tileSize": 256
                            }
                          },
                          "layers": [
                            {
                              "id": "osm",
                              "type": "raster",
                              "source": "osm"
                            }
                          ]
                        }
                        """.trimIndent()
                        )
                    )
                    { style ->

                        styleLoaded = true

                        if (hasPermission) {
                            map.locationComponent.apply {
                                activateLocationComponent(
                                    LocationComponentActivationOptions
                                        .builder(context, style)
                                        .useDefaultLocationEngine(false)
                                        .build()
                                )
                                isLocationComponentEnabled = true
                                cameraMode = CameraMode.NONE
                                renderMode = RenderMode.NORMAL
                            }
                        }

                        map.uiSettings.isAttributionEnabled = false
                    }
                }

                // ✅ Marker update (har baar safe)
                if (hasPermission) {
                    map.locationComponent.forceLocationUpdate(locationObject)
                }

                // ✅ Camera move ONLY when needed
                if (!hasCenteredOnce || recenterRequested) {
                    map.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(
                                locationObject.latitude,
                                locationObject.longitude
                            ),
                            14.0
                        )
                    )
                    hasCenteredOnce = true
                    recenterRequested = false
                }
            }
        }
    )
}