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