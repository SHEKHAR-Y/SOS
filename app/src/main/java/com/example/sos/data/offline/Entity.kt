package com.example.sos.data.offline

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Locations")
data class Table1(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val latitude: Double,
    val longitude: Double,
    val timeStamp: Long
)

@Entity(tableName = "User")
data class Table2(
    @PrimaryKey
    val id: Int = 1,
    val name: String
)

@Entity(tableName = "Emergency_Contacts")
data class Table3(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val phoneNumber: String
)