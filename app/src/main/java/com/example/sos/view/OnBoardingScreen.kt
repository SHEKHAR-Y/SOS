package com.example.sos.view

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.sos.R
import com.example.sos.module.OnBoardingSteps
import com.example.sos.viewModel.RoomViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnBoardingScreen(
    onSuccess: () -> Unit
) {

    var step: OnBoardingSteps by remember { mutableStateOf(OnBoardingSteps.WELCOME) }
    var progress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(step) {
        val currentStep = step.ordinal + 1f
        progress = (currentStep.toFloat() / 3f).coerceIn(0f, 1f)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "On-Boarding",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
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
                ),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProgressBarOfOnBoarding(progress)
            when (step) {
                OnBoardingSteps.WELCOME -> {
                    WelcomeStep(
                        onNext = {
                            step = OnBoardingSteps.EXPLAIN
                        })
                }

                OnBoardingSteps.EXPLAIN -> {
                    ExplainStep(
                        onNext = {
                            step = OnBoardingSteps.AKS_PERMISSION
                        }, onClickBack = {
                            step = OnBoardingSteps.WELCOME
                        })
                }

                OnBoardingSteps.AKS_PERMISSION -> {
                    AskPermissionStep(
                        onClickBack = {
                            step = OnBoardingSteps.EXPLAIN
                        }, onSuccess = {
                            onSuccess()
                        })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeStep(
    onNext: () -> Unit,
    roomViewModel: RoomViewModel = hiltViewModel()
) {
    var name by remember { mutableStateOf<String?>(null) }
    val nameInserted by roomViewModel.informationInserted.collectAsState()

    LaunchedEffect(nameInserted) {
        if(nameInserted != null && nameInserted != 0L) {
            println("insert success : $nameInserted")
            onNext()
        } else {
            println("either failed or in process: $nameInserted")
        }
    }

    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = 20.dp,
                bottom = 10.dp,
                start = 10.dp,
                end = 10.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Your personal emergency companion",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "In dangerous situations, every second matters. This app helps you alert trusted contacts and share your location instantly.",
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Light,
                textAlign = TextAlign.Center
            )
        )
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(
            value = name ?: "",
            onValueChange = {
                name = it
            },
            modifier = Modifier
                .fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            ),
            placeholder = {
                Text(
                    "What should we call you?",
                    style = MaterialTheme.typography.bodySmall.copy(
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    ),
                )
            },
            shape = RoundedCornerShape(15),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary,
            )
        )
        Spacer(Modifier.weight(1f))
        Text(
            buildAnnotatedString {
                append("On the next screen, you will be informed about ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("Precise Location")
                }
                append(". Please read ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("'Carefully'")
                }
                append(" to continue.")
            },
            style = MaterialTheme.typography.bodySmall.copy(
                textAlign = TextAlign.Center
            )
        )
        Spacer(Modifier.height(5.dp))
        Button(
            onClick = {
                if(name.isNullOrEmpty()){
                    // do nothing
                    Toast.makeText(context, "Name can't be Empty", Toast.LENGTH_LONG).show()
                } else {
                    roomViewModel.insertUserInformation(name!!)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ),
            shape = RoundedCornerShape(15.dp)
        ) {
            Text(
                "Next",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold
                ),
            )
        }

    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplainStep(
    onNext: () -> Unit,
    onClickBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = 20.dp,
                bottom = 10.dp,
                start = 10.dp,
                end = 10.dp
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "How SOS Keeps You Safe, Permission Required",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        )
        Spacer(Modifier.height(10.dp))
        Text(
            buildAnnotatedString {
                append("To protect you in an emergency, we need a few permissions:\n\n")

                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("• Precise Location")
                }
                append(" – to share your exact position with your emergency contacts\n\n")

                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("• Notifications")
                }
                append(" – to send alerts and status updates\n\n")

                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("• Background Location")
                }
                append(" – so help can reach you even if the app is closed\n\n")

                append("We ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("only")
                }
                append(" use these permissions when you trigger an SOS. Your data is ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("never")
                }
                append(" shared without your action.")
            },
            style = MaterialTheme.typography.bodySmall.copy(
                textAlign = TextAlign.Start
            )
        )
        Spacer(Modifier.height(10.dp))
        Spacer(Modifier.weight(1f))
        IconButton(
            onClick = {
                onClickBack()
            },
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background, CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.secondary, CircleShape)
        ) {
            Icon(
                painter = painterResource(R.drawable.left_arrow),
                null,
                modifier = Modifier
                    .size(24.dp),
            )
        }
        Spacer(Modifier.weight(1f))
        Text(
            buildAnnotatedString {
                append("On the next screen, you will be asked to allow ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("Precise Location")
                }
                append(". Please tap ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("'Allow'")
                }
                append(" to continue.")
            },
            style = MaterialTheme.typography.bodySmall.copy(
                textAlign = TextAlign.Center
            )
        )
        Spacer(Modifier.height(5.dp))
        Button(
            onClick = {
                onNext()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ),
            shape = RoundedCornerShape(15.dp)
        ) {
            Text(
                "Got it",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold
                ),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AskPermissionStep(
    onSuccess: () -> Unit, onClickBack: () -> Unit
) {

    var askPermission by remember { mutableStateOf(false) }
    var permissionStatus by remember { mutableStateOf(false) }
    // permission launcher for location
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permission ->
        val locationGranted  = permission[Manifest.permission.ACCESS_FINE_LOCATION]
        val sendSmsGranted = permission[Manifest.permission.SEND_SMS]

        permissionStatus = (locationGranted ?: false) && (sendSmsGranted ?: false)
    }
    LaunchedEffect(askPermission) {
        if(askPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.SEND_SMS
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = 20.dp,
                bottom = 10.dp,
                start = 10.dp,
                end = 10.dp
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Final Step",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        )
        Spacer(Modifier.height(10.dp))
        Text(
            buildAnnotatedString {
                append("To send help when you need it,")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("SOS")
                }
                append(" requires access to your ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("precise location & Send SMS permissions.")
                }
            },
            style = MaterialTheme.typography.bodySmall.copy(
                textAlign = TextAlign.Center
            )
        )
        Spacer(Modifier.weight(1f))
        Icon(
            painter = painterResource(if (permissionStatus) R.drawable.allowed else R.drawable.block),
            null,
            tint = Color.Unspecified,
            modifier = Modifier
                .size(250.dp)
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    onClickBack()
                },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background, CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.secondary, CircleShape)
            ) {
                Icon(
                    painter = painterResource(R.drawable.left_arrow),
                    null,
                    modifier = Modifier
                        .size(18.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = {
                    askPermission = true
                },
                modifier = Modifier
                    .weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(15)
            ) {
                Text(
                    "Ask Permission",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.weight(1f))
        Text(
            buildAnnotatedString {
                append("Once allowed ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("Precise Location")
                }
                append(". Please tap ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("'Finish'")
                }
                append(" to continue.")
            },
            style = MaterialTheme.typography.bodySmall.copy(
                textAlign = TextAlign.Center
            )
        )
        Spacer(Modifier.height(5.dp))
        Button(
            onClick = {
                onSuccess()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ),
            shape = RoundedCornerShape(15.dp)
        ) {
            Text(
                "Finish",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
fun ProgressBarOfOnBoarding(
    progress: Float
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth(),
            color = Color.Black,
            trackColor = Color.LightGray,
            gapSize = 2.dp
        )
    }
}