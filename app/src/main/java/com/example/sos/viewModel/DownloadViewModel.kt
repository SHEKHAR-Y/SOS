package com.example.sos.viewModel

import androidx.lifecycle.ViewModel
import com.example.sos.data.repo.DownloadRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DownloadViewModel @Inject constructor(
    private val downloadRepo: DownloadRepo
) : ViewModel(){
}