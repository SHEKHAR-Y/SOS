package com.example.sos.data.offline

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface Dao {

    // Get all the saved location
    @Query("SELECT * FROM Locations")
    fun getAllLocations(): Flow<List<Table1>>
}