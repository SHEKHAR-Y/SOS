package com.example.sos.view

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.sos.R
import com.example.sos.data.repo.NetworkManager
import com.example.sos.viewModel.LocationViewModel
import com.example.sos.viewModel.MainViewModel
import com.example.sos.viewModel.RoomViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashBoard(
    onClickBack: () -> Boolean,
    onClickInsert: () -> Unit,
    onTriggerSos: () -> Unit,
    offlineMap:() -> Unit,
    locationViewModel: LocationViewModel = hiltViewModel(),
    roomViewModel: RoomViewModel = hiltViewModel(),
    mainViewModel: MainViewModel = hiltViewModel(),
) {
    val context = LocalContext.current

    val userInformation by roomViewModel.userInformation.collectAsState()
    val emergencyContacts by roomViewModel.emergencyContacts.collectAsState()
    val isOnline by mainViewModel.isOnline.collectAsState()

    var showWarningDialog by remember { mutableStateOf(false) }

    // current time and date
    val currentTimeDate = LocalDateTime.now()
    val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")
    val formattedDateTime = currentTimeDate
        .format(formatter)
        .uppercase()

    // check for the permission of the precise location if not given then give alert to user
    val hasFineLocationPermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    LaunchedEffect(Unit) {
        roomViewModel.getUserInformation()
    }

    LaunchedEffect(hasFineLocationPermission) {
        if (!hasFineLocationPermission) {
            showWarningDialog = true
        }
    }

    if (showWarningDialog) {
        WarningDialog(
            onDismiss = {
                showWarningDialog = false
            }
        )
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.background
            ) {
                Text(
                    "Menu",
                    modifier = Modifier
                        .padding(20.dp),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
                HorizontalDivider(
                    Modifier
                        .padding(10.dp)
                        .fillMaxWidth(),
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(10.dp))
                NavigationDrawerItem(
                    label = {
                        Text(
                            "Add Emergency Contact",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    },
                    selected = false,
                    onClick = {
                        scope.launch {
                            drawerState.close()
                        }
                        onClickInsert()
                    },
                )
                NavigationDrawerItem(
                    label = {
                        Text(
                            "Maps",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    },
                    selected = false,
                    onClick = {
                    },
                )
                NavigationDrawerItem(
                    label = {
                        Text(
                            "Privacy & Policy",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    },
                    selected = false,
                    onClick = {
                    },
                )
                NavigationDrawerItem(
                    label = {
                        Text(
                            "Help",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    },
                    selected = false,
                    onClick = {
                    },
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            "Home",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    drawerState.open()
                                }
                            }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.menu),
                                null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = paddingValues.calculateTopPadding(),
                        bottom = 20.dp,
                        start = 20.dp,
                        end = 20.dp
                    )
                    .navigationBarsPadding()
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .padding(10.dp)

                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Hello, ${userInformation?.name?.uppercase()}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier
                                .padding(top = 20.dp)
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            formattedDateTime,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(Modifier.height(5.dp))
                        Row(
                            modifier = Modifier
                                .padding(20.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        )
                        {
                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    "Network Connectivity",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Normal
                                    )
                                )
                                Text(
                                    if (isOnline) "ONLINE" else "OFFLINE",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isOnline) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                    )
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    "Location Access",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Normal
                                    )
                                )
                                Text(
                                    if (hasFineLocationPermission && isOnline) "GPS + Network based" else if (hasFineLocationPermission) "GPS" else "OFF",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.End,
                                        color = if (hasFineLocationPermission || isOnline) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                    )
                                )
                            }
                        }
                        Button(
                            onClick = {
                                offlineMap()
                            },
                            modifier = Modifier
                                .padding(top = 10.dp, bottom = 20.dp, start = 20.dp, end = 20.dp)
                                .fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Black,
                                contentColor = Color.White
                            ),
                            shape = RectangleShape
                        ) {
                            Text(
                                "DOWNLOAD OFFLINE MAP",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }

                    }
                }
                item {
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onTriggerSos()
                        },
                        modifier = Modifier
                            .padding(10.dp)
                            .fillMaxSize()
                            .aspectRatio(1f)
                            .border(10.dp, MaterialTheme.colorScheme.errorContainer, CircleShape),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = Color.White
                        ),
                        shape = CircleShape,
                    ) {
                        Text(
                            "SOS",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }
                item {
                    Column(
                        modifier = Modifier
                            .padding(10.dp)
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        Text(
                            "Emergency Contact",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 20.dp)
                                .fillMaxWidth()
                        ) {
                            when{
                                !emergencyContacts.isNullOrEmpty()->{
                                    Text(
                                        emergencyContacts!![0].name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Normal
                                        ),
                                    )
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        emergencyContacts!![0].phoneNumber,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                    )
                                    Text(
                                        if(emergencyContacts!!.size > 1) " & more..." else "" ,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                    )
                                }
                                else -> {
                                    Text(
                                        "Add at-least one emergency contact to  inform in case of Emergency",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Normal,
                                            textAlign = TextAlign.Justify
                                        ),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                onClickInsert()
                            },
                            modifier = Modifier
                                .padding(top = 10.dp, bottom = 20.dp, start = 20.dp, end = 20.dp)
                                .fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Black,
                                contentColor = Color.White
                            ),
                            shape = RectangleShape
                        ) {
                            Text(
                                "Manage Emergency Contact",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun WarningDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        ElevatedCard(
            shape = RoundedCornerShape(15.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Permission Required",
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Default.Close,
                            null,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x66FFFF00))
                        .drawBehind {
                            val stroke = 4.dp.toPx()
                            drawLine(
                                color = Color(0xffB78103),
                                start = Offset(0f, stroke),
                                end = Offset(0f, size.height - stroke),
                                strokeWidth = stroke,
                                cap = StrokeCap.Round
                            )
                        }
                ) {
                    Text(
                        buildAnnotatedString {
                            withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold)) {
                                append("Warning")
                            }
                            append("\n" + "\n")
                            withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold)) {
                                append("Location permission ")
                            }
                            append("is required for the SOS feature to function properly. In addition, enabling ")
                            withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold)) {
                                append("precise location ")
                            }
                            append("is strongly recommended.")
                            withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold)) {
                                append("Approximate location can be inaccurate ")
                            }
                            append("by several kilometers, which may delay or misdirect help in an emergency. Precise location access ensures that accurate coordinates are shared with your emergency contacts so assistance can reach you quickly and reliably.")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            textAlign = TextAlign.Justify,
                            color = Color(0xffB78103)
                        )
                    )
                }
                Spacer(Modifier.height(20.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x66FFFF00))
                        .drawBehind {
                            val stroke = 4.dp.toPx()
                            drawLine(
                                color = Color(0xffB78103),
                                start = Offset(0f, stroke),
                                end = Offset(0f, size.height - stroke),
                                strokeWidth = stroke,
                                cap = StrokeCap.Round
                            )
                        }
                ) {
                    Text(
                        buildAnnotatedString {

                            withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold)) {
                                append("Warning")
                            }
                            append("\n" + "\n")
                            append("At least ")
                            withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold)) {
                                append("one emergency contact ")
                            }
                            append("is required for the SOS feature to work properly. However, it is strongly")
                            withStyle(style = SpanStyle(fontWeight = FontWeight.SemiBold)) {
                                append(" recommended to add 2–3 trusted contacts.  ")
                            }
                            append("Having multiple contacts increases the chances that someone will be available to respond immediately when you need help.")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            textAlign = TextAlign.Justify,
                            color = Color(0xffB78103)
                        )
                    )
                }
            }
        }
    }
}
