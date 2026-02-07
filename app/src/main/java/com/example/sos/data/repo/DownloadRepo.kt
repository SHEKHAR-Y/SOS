package com.example.sos.data.repo

import com.example.sos.data.Retrofit.DownloadApiService
import javax.inject.Inject

class DownloadRepo @Inject constructor(
    private val downloadApiService: DownloadApiService
) {
}