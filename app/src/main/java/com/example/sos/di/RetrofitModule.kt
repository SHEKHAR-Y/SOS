package com.example.sos.di

import com.example.sos.data.Retrofit.DownloadApiService
import com.example.sos.data.Retrofit.DownloadRetrofit
import com.example.sos.data.Retrofit.SearchApiService
import com.example.sos.data.Retrofit.SearchRetrofit
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RetrofitModule {

    private const val baseUrlSearch = "https://nominatim.openstreetmap.org/"
    private const val baseUrlDownload = "https://tile.openstreetmap.org/"

    @Provides
    @Singleton
    fun getLoggingInterceptor(): HttpLoggingInterceptor{
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
    }

    @Provides
    @Singleton
    fun getOkHttpClient(loggingInterceptor: HttpLoggingInterceptor): OkHttpClient{
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @SearchRetrofit
    fun provideSearchRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrlSearch)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    @DownloadRetrofit
    fun provideDownloadRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrlDownload)
            .client(okHttpClient)
            .build()
    }

    @Provides
    @Singleton
    fun provideSearchApiService(@SearchRetrofit retrofit: Retrofit): SearchApiService = retrofit.create(SearchApiService::class.java)


    @Provides
    @Singleton
    fun provideDownloadApiService(@DownloadRetrofit retrofit: Retrofit): DownloadApiService = retrofit.create(DownloadApiService::class.java)

}