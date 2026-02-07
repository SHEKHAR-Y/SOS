package com.example.sos.viewModel

import android.Manifest
import android.content.Context
import android.location.Location
import androidx.annotation.RequiresPermission
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.concurrent.AtomicBoolean
import com.example.sos.data.location.LocationProvider
import com.example.sos.data.offline.Table3
import com.example.sos.data.sms.SMSRepo
import com.example.sos.module.DownloadState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import kotlin.emptyArray

@HiltViewModel
class LocationViewModel @Inject constructor (
    @ApplicationContext context: Context
): ViewModel(){

    private val locationProvider = LocationProvider(context)
    private val smsProvider = SMSRepo(context)

    // send sms
    private val smsGate = AtomicBoolean(false)

    // testing location
    private var _location = MutableStateFlow<Location?>(null)
    val location = _location.asStateFlow()
    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    fun fetchLocation(){
        locationProvider.onStartLocationFetch { location ->
            _location.value = location
        }
    }

    fun sendSosSms(emergencyContacts: List<Table3>?) {
        if (emergencyContacts.isNullOrEmpty() && _location.value == null) return
        if (!smsGate.compareAndSet(false, true)) return

        viewModelScope.launch {
            smsProvider.sendSms(_location.value, emergencyContacts)
            delay(30_000)
            smsProvider.sendUpdated(_location.value, emergencyContacts)
        }
    }


    // stop
    fun stopLocation(){
        locationProvider.stop()
    }

    // download offline map
    private val _downloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val downloadState = _downloadState.asStateFlow()

    fun downloadMap(
        context: Context,
        url: String,
        fileName: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val mapsDir = File(context.filesDir, "maps")
                if (!mapsDir.exists()) mapsDir.mkdirs()

                val outFile = File(mapsDir, fileName)

                // 🚫 BLOCK RE-DOWNLOAD
                if (outFile.exists()) {
                    println("download failed due to duplicate download")
                    _downloadState.value = DownloadState.Success
                    return@launch
                }

                val connection = URL(url).openConnection() as HttpURLConnection
                connection.connect()

                val totalSize = connection.contentLength
                var downloaded = 0
                println("$downloaded /$totalSize")

                connection.inputStream.use { input ->
                    outFile.outputStream().use { output ->
                        val buffer = ByteArray(8 * 1024)
                        var read: Int

                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                            downloaded += read
                            val progress = (downloaded * 100) / totalSize
                            _downloadState.value = DownloadState.Progress(progress)
                        }
                    }
                }

                _downloadState.value = DownloadState.Success
                fetchDownloadedFileInformation(context)

            } catch (e: Exception) {
                _downloadState.value = DownloadState.Error(e)
            }
        }
    }


    private val _downloadedMaps =
        MutableStateFlow<List<File>>(emptyList())

    val downloadedMaps = _downloadedMaps.asStateFlow()
    // fetch files
    fun fetchDownloadedFileInformation(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val mapsDir = File(context.filesDir, "maps")
            val files = mapsDir.listFiles { file ->
                file.extension == "map"
            }?.toList() ?: emptyList()

            _downloadedMaps.value = files
        }
    }

}