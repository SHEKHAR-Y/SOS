package com.example.sos.di

import android.content.Context
import androidx.room.Room
import com.example.sos.data.offline.Dao
import com.example.sos.data.offline.LocationRoomDatabase
import com.example.sos.data.offline.MIGRATION1_2
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RoomModule {

    @Provides
    @Singleton
    fun provideRoomDatabase(@ApplicationContext context: Context): LocationRoomDatabase{
        return Room.databaseBuilder(
            context,
            LocationRoomDatabase::class.java,
            "LocationDatabase"
        )
            .addMigrations(MIGRATION1_2)
            .build()
    }

    @Provides
    @Singleton
    fun provideDao(database: LocationRoomDatabase): Dao{
        return database.dao()
    }
}