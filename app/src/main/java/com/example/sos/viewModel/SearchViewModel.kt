package com.example.sos.viewModel

import androidx.lifecycle.ViewModel
import com.example.sos.data.repo.SearchRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepo: SearchRepo
): ViewModel(){

}