package com.example.sos.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sos.data.repo.DataStoreRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DataStoreViewModel @Inject constructor(
    private val dataStore: DataStoreRepo
) : ViewModel() {

    // get the entry from dataStore
    private val _AppEntryPoint = MutableStateFlow<Boolean?>(null)
    val AppEntryPoint = _AppEntryPoint.asStateFlow()

    fun getEntry() {
        viewModelScope.launch {
            dataStore.EntryFlow
                .catch {
                    println("value change of ENTRY_KEY failed")
                }
                .collect { entry ->
                _AppEntryPoint.value = entry
            }
        }
    }

    // change the entry once user completed on boarding
    fun setEntry(entry: Boolean){
        viewModelScope.launch {
            dataStore.setEntry(entry)
        }
    }
}