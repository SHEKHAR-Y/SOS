package com.example.sos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.sos.module.AppEntry
import com.example.sos.module.DashBoard
import com.example.sos.module.EmergencyContact
import com.example.sos.module.Map
import com.example.sos.module.OnBoarding
import com.example.sos.module.SosTriggered
import com.example.sos.ui.theme.SOSTheme
import com.example.sos.view.DashBoard
import com.example.sos.view.InsertEmergencyContactScreen
import com.example.sos.view.OfflineMapScreen
import com.example.sos.view.OnBoardingScreen
import com.example.sos.view.SosTriggeredScreen
import com.example.sos.viewModel.DataStoreViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.io.File

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        File(filesDir, "maps").mkdirs()


        enableEdgeToEdge()
        setContent {
            SOSTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation(
    dataStoreViewModel: DataStoreViewModel = hiltViewModel()
) {

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(Unit) {
        dataStoreViewModel.getEntry()
    }

    NavHost(
        navController = navController,
        startDestination = AppEntry
    ) {
        composable<AppEntry> {
            // decide which screen to open
            // use datastore to store the flag bit that store data that user completed on boarding or not
            val entry by dataStoreViewModel.AppEntryPoint.collectAsState()

            LaunchedEffect(entry) {
                println(entry)
                when (entry) {
                    true -> {
                        navController.navigate(DashBoard) {
                            popUpTo<AppEntry> { inclusive = true }
                        }
                    }

                    false -> {
                        navController.navigate(OnBoarding) {
                            popUpTo<AppEntry> { inclusive = true }
                        }
                    }

                    null -> {

                    }
                }
            }

        }

        composable<OnBoarding> {
            val entry by dataStoreViewModel.AppEntryPoint.collectAsState()

            OnBoardingScreen(
                onSuccess = {
                    dataStoreViewModel.setEntry(true)
                    if (entry == true) {
                        navController.navigate(DashBoard) {
                            popUpTo<OnBoarding> { inclusive = true }
                        }
                    }
                }
            )
        }

        composable<DashBoard> {
            DashBoard(
                onClickBack = {
                    navController.popBackStack()
                },
                onClickInsert = {
                    navController.navigate(EmergencyContact)
                },
                onTriggerSos = {
                    navController.navigate(SosTriggered)
                },
                offlineMap = {
                    navController.navigate(Map)
                }
            )
        }

        composable<EmergencyContact> {
            InsertEmergencyContactScreen(
                onClickBack = {
                    navController.popBackStack()
                }
            )
        }

        composable <SosTriggered>{
            SosTriggeredScreen(
                onStop = {
                    navController.popBackStack()
                }
            )
        }

        composable <Map>{
            OfflineMapScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}