package com.example.sos.di

import com.example.sos.data.repo.ConnectivityObserver
import com.example.sos.data.repo.NetworkManager
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {

    @Binds
    @Singleton
    abstract fun bindNetworkObserver(networkManager: NetworkManager): ConnectivityObserver
}