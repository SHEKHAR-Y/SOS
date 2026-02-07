package com.example.sos.view

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.sos.R
import com.example.sos.viewModel.LocationViewModel
import com.example.sos.viewModel.MainViewModel
import com.example.sos.viewModel.RoomViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@androidx.annotation.RequiresPermission(allOf = [android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION])
@Composable
fun SosTriggeredScreen(
    onStop: () -> Unit,
    locationViewModel: LocationViewModel = hiltViewModel(),
    mainViewModel: MainViewModel = hiltViewModel(),
    roomViewModel: RoomViewModel = hiltViewModel()
) {
    /*
    * when user is online show online map with its pin point location
    * when user offline give option to the user to select the correct offline map
    * if no offline map available handle the state of no offline map
    * */

    LaunchedEffect(Unit) {
        locationViewModel.fetchLocation()
    }

    val emergencyContacts by roomViewModel.emergencyContacts.collectAsState()
    val locationObject by locationViewModel.location.collectAsState()

    locationViewModel.sendSosSms(emergencyContacts) // send sos to emergency contacts

    // time formatting
    val timeOfData = locationObject?.time
    val instant = timeOfData?.let {
        Instant.ofEpochMilli(it)
    }
    val dateTime = instant?.atZone(ZoneId.systemDefault())?.toLocalDateTime()
    val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")
    val formattedDate = dateTime?.format(formatter)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "SOS",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            onStop()
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.left_arrow),
                            null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    bottom = 20.dp,
                    start = 20.dp,
                    end = 20.dp
                )
                .navigationBarsPadding()
        ) {
            // title
            Text(
                "SOS Button Triggered",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(Modifier.height(10.dp))
            Text(
                buildAnnotatedString {
                    append("• ")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold)) {
                        append("Your emergency contacts have been alerted ")
                    }
                    append("and your location is being shared.\n\n")

                    append("• ")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold)) {
                        append("Current coordinates & location accuracy ")
                    }
                    append("are shown below to help responders find you faster.\n\n")

                    append("• ")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold)) {
                        append("Stay where you are ")
                    }
                    append("if it is safe to do so.\n\n")

                    append("• ")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold)) {
                        append("Remain alert ")
                    }
                    append("to your surroundings.\n\n")

                    append("• ")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold)) {
                        append("Keep this screen open ")
                    }
                    append("until assistance arrives.")
                },
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Start
            )

            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(10.dp)
                    .fillMaxWidth()
            ) {

                OnlineMapScreen(
                    locationObject,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )

                Spacer(Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .background(Color.White)
                        .padding(10.dp)
                        .fillMaxWidth()
                ) {
                    if (locationObject != null) {

                        Row(Modifier.fillMaxWidth()) {
                            LocationItem("Latitude", "${locationObject?.latitude}")
                            Spacer(Modifier.weight(1f))
                            LocationItem("Longitude", "${locationObject?.longitude}")
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(Modifier.fillMaxWidth()) {
                            LocationItem("Altitude", "${locationObject?.altitude} m")
                            Spacer(Modifier.weight(1f))
                            LocationItem("Accuracy", "${locationObject?.accuracy} m")
                        }

                        Spacer(Modifier.height(10.dp))

                        LocationItem("Time", formattedDate ?: "--")
                    } else {
                        Text("Fetching location…")
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Stop button
                Button(
                    onClick = {
                        locationViewModel.stopLocation()
                        onStop()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text(
                        "Stop",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                    )
                }
            }

        }
    }
}

@Composable
fun LocationItem(
    name: String,
    detail: String
) {
    Column {
        SelectionContainer() {
            Text(
                name,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Normal
                )
            )
        }
        Spacer(Modifier.height(5.dp))
        SelectionContainer() {
            Text(
                detail,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}
