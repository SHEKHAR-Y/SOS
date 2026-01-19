package com.example.sos.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sos.data.offline.Table1
import com.example.sos.data.offline.Table2
import com.example.sos.data.offline.Table3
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

    fun insertUserInformation(name: String) {
        viewModelScope.launch {
            try {
                val result = roomRepo.insertInformation(name)
                _informationInserted.value = result
            } catch (e: Exception) {
                println(e.message)
                _informationInserted.value = 0L
            }
        }
    }

    // get user information
    private val _userInformation = MutableStateFlow<Table2?>(null)
    val userInformation = _userInformation.asStateFlow()

    fun getUserInformation() {
        viewModelScope.launch {
            roomRepo.getInformation()
                .catch { e ->
                    println(e.message)
                    _userInformation.value = null
                }
                .collect { result ->
                    _userInformation.value = result
                }
        }
    }

    // insert emergency contacts
    private val _emergencyContactInserted = MutableStateFlow<Long?>(null)
    val emergencyContactInserted = _emergencyContactInserted.asStateFlow()

    fun insertEmergencyContact(name: String, phoneNumber: String) {
        viewModelScope.launch {
            try {
                val data = Table3(name = name, phoneNumber =  phoneNumber)
                val result = roomRepo.insertEmergencyContact(data)
                _emergencyContactInserted.value = result
            } catch (e: Exception) {
                println(e.message)
                _emergencyContactInserted.value = 0L
            }
        }
    }

    fun resetEmergencyContactInserted(){
        _emergencyContactInserted.value = null
    }


    // get emergency contacts
    private val _emergencyContacts = MutableStateFlow<List<Table3>?>(null)
    val emergencyContacts = _emergencyContacts.asStateFlow()

    fun getEmergencyContacts() {
        viewModelScope.launch {
            roomRepo.getEmergencyContacts()
                .catch { e ->
                    println(e.message)
                    _emergencyContacts.value = null
                }
                .collect { result ->
                    _emergencyContacts.value = result
                }
        }
    }

    // remove emergency contact
    fun removeEmergencyContact(id: Int){
        viewModelScope.launch {
            try {
                roomRepo.removeEmergencyContact(id)
            } catch (e: Exception){
                println(e.message)
            }
        }
    }
}