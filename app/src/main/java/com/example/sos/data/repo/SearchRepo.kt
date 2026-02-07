package com.example.sos.data.repo

import com.example.sos.data.Retrofit.SearchApiService
import javax.inject.Inject

class SearchRepo @Inject constructor(
    private val searchApiService: SearchApiService
) {
}