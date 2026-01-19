package com.example.sos.data.offline

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Table1::class, Table2::class, Table3::class], version = 2)
abstract class LocationRoomDatabase: RoomDatabase() {
    abstract fun dao(): Dao
}