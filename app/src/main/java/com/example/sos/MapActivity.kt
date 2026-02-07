package com.example.sos

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.sos.viewModel.LocationViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import org.mapsforge.core.model.BoundingBox
import org.mapsforge.core.model.LatLong
import org.mapsforge.map.android.graphics.AndroidGraphicFactory
import org.mapsforge.map.android.util.AndroidUtil
import org.mapsforge.map.android.view.MapView
import org.mapsforge.map.layer.overlay.Circle
import org.mapsforge.map.layer.renderer.TileRendererLayer
import org.mapsforge.map.reader.MapFile
import org.mapsforge.map.rendertheme.InternalRenderTheme
import java.io.File

@AndroidEntryPoint
class MapActivity : AppCompatActivity() {

    // ViewModel

    // Mapsforge
    private lateinit var mapView: MapView
    private lateinit var boundingBox: BoundingBox
    private var isMapReady = false
    private val locationViewModel: LocationViewModel by viewModels()


    // User location layer
    private var userLocationCircle: Circle? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1️⃣ ViewModel (NON-Compose way)

        // 2️⃣ Get offline map path
        val mapPath = intent.getStringExtra("map_path") ?: return
        val mapFile = File(mapPath)
        if (!mapFile.exists()) return

        // 3️⃣ Init Mapsforge
        AndroidGraphicFactory.createInstance(application)

        mapView = MapView(this).apply {
            isClickable = true
            mapScaleBar.isVisible = true
            setBuiltInZoomControls(true)
        }

        setContentView(mapView)

        // 4️⃣ Load map file
        val mapDataStore = MapFile(mapFile)
        boundingBox = mapDataStore.boundingBox()

        mapView.model.mapViewPosition.apply {
            setCenter(boundingBox.centerPoint)
            setZoomLevel(12)
        }

        val tileCache = AndroidUtil.createTileCache(
            this,
            "mapcache",
            mapView.model.displayModel.tileSize,
            1f,
            mapView.model.frameBufferModel.overdrawFactor
        )

        val tileLayer = TileRendererLayer(
            tileCache,
            mapDataStore,
            mapView.model.mapViewPosition,
            AndroidGraphicFactory.INSTANCE
        ).apply {
            setXmlRenderTheme(InternalRenderTheme.DEFAULT)
        }

        mapView.layerManager.layers.add(tileLayer)
        isMapReady = true

        // 5️⃣ Permission check + start GPS
        val hasPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            locationViewModel.fetchLocation()
        }

        // 6️⃣ Observe location updates
        lifecycleScope.launch {
            locationViewModel.location.collect { location ->
                location?.let {
                    updateUserLocationOnMap(it)
                }
            }
        }
    }

    private fun updateUserLocationOnMap(location: Location) {
        if (!isMapReady) return

        val latLong = LatLong(location.latitude, location.longitude)

        // ❌ Location outside downloaded map
        if (!boundingBox.contains(latLong)) {
            return
        }

        // 🔁 Remove old dot
        userLocationCircle?.let {
            mapView.layerManager.layers.remove(it)
        }
        val paint = AndroidGraphicFactory.INSTANCE.createPaint().apply {
            color = Color.BLUE
            strokeWidth = 0f
            setStyle(org.mapsforge.core.graphics.Style.FILL)
        }


        // 🔵 New user dot
        userLocationCircle = Circle(
            latLong,
            8f,
            paint,
            null
        )

        mapView.layerManager.layers.add(userLocationCircle)

        // 🎯 Move camera
        mapView.model.mapViewPosition.setCenter(latLong)
    }

    override fun onDestroy() {
        super.onDestroy()
        mapView.destroyAll()
    }
}
