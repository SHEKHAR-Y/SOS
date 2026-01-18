package com.example.sos.data.offline

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Table1::class, Table2::class], version = 1)
abstract class LocationRoomDatabase: RoomDatabase() {
    abstract fun dao(): Dao
}