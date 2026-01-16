package com.example.sos.view

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.sos.R
import com.example.sos.module.OnBoardingSteps

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnBoardingScreen(
    onClickExit: () -> Unit, onSuccess: () -> Unit
) {

    var step: OnBoardingSteps by remember { mutableStateOf(OnBoardingSteps.WELCOME) }


    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (step) {
            OnBoardingSteps.WELCOME -> {
                WelcomeStep(
                    onNext = {
                        step = OnBoardingSteps.EXPLAIN
                    }, onClickExit = {
                        onClickExit()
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeStep(
    onNext: () -> Unit, onClickExit: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Welcome"
                    )
                })
        }) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding(), bottom = 20.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {


            Spacer(Modifier.weight(1f))
            Button(
                onClick = {
                    onNext()
                }, modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Next"
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplainStep(
    onNext: () -> Unit, onClickBack: () -> Unit
) {

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = {
                Text(
                    "Permission"
                )
            }, navigationIcon = {
                IconButton(
                    onClick = {
                        onClickBack()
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
                    bottom = 20.dp,
                    start = 20.dp,
                    end = 20.dp
                ),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "We are asking for some permission for you and your consent is most important" + "\nJust give the permission for the precise working of app"
            )
            Spacer(Modifier.weight(1f))
            Button(
                onClick = {
                    onNext()
                }, modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Next"
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AskPermissionStep(
    onSuccess: () -> Unit, onClickBack: () -> Unit
) {

    var permissionStatus by remember { mutableStateOf(false) }
    // permission launcher for location
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if(isGranted){
            permissionStatus = true
        }
    }
    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = {
                Text(
                    "Permission"
                )
            }, navigationIcon = {
                IconButton(
                    onClick = {
                        onClickBack()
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
                    bottom = 20.dp,
                    start = 20.dp,
                    end = 20.dp
                ),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "We are asking for some permission for you and your consent is most important"
            )
            Text(
                text = if(permissionStatus) "Permission Granted" else "Permission Blocked"
            )
            Spacer(Modifier.weight(1f))
            Button(
                onClick = {
                    onSuccess()
                }, modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Finish"
                )
            }
        }
    }
}