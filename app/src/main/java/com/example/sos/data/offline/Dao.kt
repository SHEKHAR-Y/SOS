package com.example.sos.data.offline

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface Dao {

    // Get all the saved location
    @Query("SELECT * FROM Locations")
    fun getAllLocations(): Flow<List<Table1>>

    // insert user information
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(table2: Table2): Long

    // get user information
    @Query("SELECT * FROM User WHERE id = 1")
    fun getUserInfo(): Flow<Table2?>

    // insert emergency contacts
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmergencyContact(table3: Table3): Long

    // get emergency contacts
    @Query("SELECT * FROM Emergency_Contacts")
    fun getEmergencyContacts(): Flow<List<Table3>>

    // remove emergency contact
    @Query("DELETE FROM Emergency_Contacts WHERE id = :id")
    suspend fun removeEmergencyContact(id: Int): Int

}