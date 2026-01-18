package com.example.sos.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sos.data.offline.Table1
import com.example.sos.data.repo.RoomRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

@HiltViewModel
class RoomViewModel @Inject constructor(
    private val roomRepo: RoomRepo
) : ViewModel() {


    // location which were saved when user was offline
    private val _offlineLocations = MutableStateFlow<List<Table1>>(emptyList())
    val offlineLocations = _offlineLocations.asStateFlow()

    fun getAllLocationsFromRoom() {
        viewModelScope.launch {
            roomRepo.getAllLocations()
                .catch { e ->
                    println(e.message)
                    // emit empty list in case of error
                    _offlineLocations.value = emptyList()
                }
                .collect { result ->
                    _offlineLocations.value = result
                }

        }
    }

    // insert user information (name)
    private val _informationInserted = MutableStateFlow<Long?>(null)
    val informationInserted = _informationInserted.asStateFlow()

    fun insertUserInformation(name: String){
        viewModelScope.launch {
            try {
                val result = roomRepo.insertInformation(name)
                _informationInserted.value = result
            } catch (e: Exception){
                println(e.message)
                _informationInserted.value = 0L
            }
        }
    }
}