package com.example.sos.module

sealed class DownloadState {
    object Idle : DownloadState()
    data class Progress(val percent: Int) : DownloadState()
    object Success : DownloadState()
    data class Error(val throwable: Throwable) : DownloadState()
}
