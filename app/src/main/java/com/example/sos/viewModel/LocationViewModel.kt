package com.example.sos.viewModel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import com.example.sos.data.location.LocationProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@HiltViewModel
class LocationViewModel @Inject constructor (
    @ApplicationContext context: Context
): ViewModel(){

    private val locationProvider = LocationProvider(context)

    // testing location
    fun fetchLocation(){
        locationProvider.captureLocation { location ->
            if(location != null){
                println(location)
                println(location.accuracy)
                println(location.provider)
                println(location.altitude)
                println(location.latitude)
                println(location.longitude)
            }
        }
    }
}