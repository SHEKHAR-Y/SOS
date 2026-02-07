package com.example.sos.view

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.sos.MapActivity
import com.example.sos.R
import com.example.sos.module.DownloadState
import com.example.sos.module.offlineMapListItem
import com.example.sos.viewModel.LocationViewModel
import java.io.File

val mapImageMap = mapOf(
    "Uttarakhand.map" to R.drawable.uttarakhand,
    "Jammu and Kashmir.map" to R.drawable.jammu_and_kashmir
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineMapScreen(
    locationViewModel: LocationViewModel = hiltViewModel(),
    onBack: () -> Boolean
) {
    val context = LocalContext.current
    // check if the permission is given
    val permissionGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    LaunchedEffect(Unit) {
        if (permissionGranted)
            locationViewModel.fetchLocation()

        locationViewModel.fetchDownloadedFileInformation(context)
    }
    val locationObject by locationViewModel.location.collectAsState()
    val downloadedMaps by locationViewModel.downloadedMaps.collectAsState()
    val downloadState by locationViewModel.downloadState.collectAsState()

    val isDownloading = downloadState is DownloadState.Progress
    val progress = (downloadState as? DownloadState.Progress)?.percent


    var searchText by remember { mutableStateOf("") }

    // list of items
    val li1 = offlineMapListItem(
        "Uttarakhand",
        "https://raw.githubusercontent.com/SHEKHAR-Y/sos_offline_map/refs/heads/Main/Uttarakhand.map",
        size = "94.5MB",
        area = "300 * 300 km",
        resource = R.drawable.uttarakhand,
    )
    val li2 = offlineMapListItem(
        "Jammu and Kashmir",
        "https://github.com/SHEKHAR-Y/sos_offline_map/releases/download/Jammu_Kashmir/Jammu_._Kashmir.map",
        size = "111.5MB",
        area = "500 * 500 km",
        resource = R.drawable.jammu_and_kashmir
    )

    val list = listOf(li1, li2)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = {
                Text(
                    "Maps", style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }, navigationIcon = {
                IconButton(
                    onClick = {
                        onBack()
                    }) {
                    Icon(
                        painter = painterResource(R.drawable.left_arrow),
                        null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            })
        }) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    start = 20.dp,
                    end = 20.dp,
                    bottom = 20.dp
                )
                .navigationBarsPadding()
        ) {
            Text(
                "Available Offline Maps",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(7))
                    .padding(10.dp)
                    .heightIn(min = 80.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item {
                    if (downloadedMaps.isEmpty()) {
                        Text(
                            "No Downloaded Map",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
                items(downloadedMaps) { file ->
                    DownloadedMapItem(
                        file = file, onClick = {
                            context.startActivity(
                                Intent(
                                    context, MapActivity::class.java
                                ).apply {
                                    putExtra("map_path", file.absolutePath)
                                })
                        })
                    Spacer(Modifier.width(10.dp))
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Download Offline Maps", style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                )
            )

            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(start = 10.dp, top = 10.dp, end = 10.dp)
                    .fillMaxWidth()
            ) {
                // search bar
                OutlinedTextField(
                    value = searchText,
                    onValueChange = {
                        searchText = it
                    },
                    shape = RoundedCornerShape(10),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            2.dp,
                            MaterialTheme.colorScheme.onBackground,
                            RoundedCornerShape(10)
                        ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center
                    ),
                    placeholder = {
                        Text(
                            "Suggestion", style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            null,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(20.dp)
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            null,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(20.dp)
                        )
                    })
            }
            LazyColumn(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(start = 10.dp, end = 10.dp, bottom = 10.dp)
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        list.forEach { item ->
                            val isDownloaded = downloadedMaps.any { it.name == "${item.name}.map" }
                            MapListItem(
                                item = item,
                                isDownloading = isDownloading,
                                progress = progress,
                                isAlreadyDownloaded = isDownloaded,
                                onCLickDownload = {
                                    locationViewModel.downloadMap(
                                        context = context,
                                        url = it.url,
                                        fileName = "${it.name}.map"
                                    )
                                })
                            Spacer(Modifier.height(2.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MapListItem(
    item: offlineMapListItem,
    isDownloading: Boolean,
    progress: Int?,
    isAlreadyDownloaded: Boolean,
    onCLickDownload: (offlineMapListItem) -> Unit
) {
    Column(
        modifier = Modifier
            .shadow(1.dp)
            .background(MaterialTheme.colorScheme.background)
            .fillMaxWidth()
            .padding(20.dp)
            .clickable(
                enabled = !isAlreadyDownloaded && !isDownloading,
                onClick = { onCLickDownload(item) }
            )
    ) {

        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Map Image
            Image(
                painter = painterResource(id = item.resource),
                contentDescription = item.name,
                modifier = Modifier
                    .size(80.dp)
                    .shadow(2.dp),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(20.dp))

            // Right Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .height(80.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        buildAnnotatedString {
                            withStyle(
                                style = SpanStyle(
                                    fontSize = 10.sp, fontWeight = FontWeight.Light
                                )
                            ) { append("Name of Map:\n") }
                            withStyle(
                                style = SpanStyle(
                                    fontWeight = FontWeight.SemiBold, fontSize = 12.sp
                                )
                            ) { append(item.name) }
                        }, style = TextStyle(textAlign = TextAlign.Start)
                    )
                    Spacer(Modifier.weight(1f))
                    if (isAlreadyDownloaded) {
                        Icon(
                            painter = painterResource(R.drawable.download_complete),
                            contentDescription = null,
                            modifier = Modifier
                                .size(15.dp)
                        )
                    }else {
                        Icon(
                            painter = painterResource(R.drawable.download_icon),
                            contentDescription = null,
                            modifier = Modifier
                                .size(15.dp)
                        )
                    }
                }
                if (isDownloading && progress != null) {
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = Color.Black,
                        trackColor = Color.LightGray
                    )
                    Text(
                        "$progress %",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.align(Alignment.End)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(buildAnnotatedString {
                        withStyle(
                            style = SpanStyle(
                                fontSize = 10.sp, fontWeight = FontWeight.Light
                            )
                        ) { append("Size:\n") }
                        withStyle(
                            style = SpanStyle(
                                fontWeight = FontWeight.SemiBold, fontSize = 12.sp
                            )
                        ) { append(item.size) }
                    }, style = TextStyle(textAlign = TextAlign.Center))

                    Spacer(modifier = Modifier.weight(1f))

                    Text(buildAnnotatedString {
                        withStyle(
                            style = SpanStyle(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Light
                            )
                        ) { append("Area:\n") }
                        withStyle(
                            style = SpanStyle(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        ) { append(item.area) }
                    }, style = TextStyle(textAlign = TextAlign.Center))
                }
            }
        }
    }
}

@Composable
fun DownloadedMapItem(
    file: File,
    onClick: () -> Unit
) {
    val sizeInMB = file.length() / (1024 * 1024)

    Row(
        modifier = Modifier
            .shadow(1.dp)
            .width(260.dp)
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onClick() }
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // LEFT IMAGE
        Image(
            painter = painterResource(
                mapImageMap[file.name] ?: R.drawable.default_map
            ),
            contentDescription = null,
            modifier = Modifier
                .size(80.dp),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))

        // RIGHT INFO
        Column(
            modifier = Modifier
                .weight(1f)
                .height(80.dp)
        ) {
            Text(
                buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            fontSize = 10.sp, fontWeight = FontWeight.Light
                        )
                    ) { append("Name of Map:\n") }
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.SemiBold, fontSize = 12.sp
                        )
                    ) { append(file.nameWithoutExtension) }
                }, style = TextStyle(textAlign = TextAlign.Start)
            )
            Spacer(Modifier.weight(1f))
            Text(buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        fontSize = 10.sp, fontWeight = FontWeight.Light
                    )
                ) { append("Size:\n") }
                withStyle(
                    style = SpanStyle(
                        fontWeight = FontWeight.SemiBold, fontSize = 12.sp
                    )
                ) { append("$sizeInMB MB") }
            }, style = TextStyle(textAlign = TextAlign.Center))

        }
    }
}

