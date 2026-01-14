package com.example.sos.data.repo

import com.example.sos.data.offline.Dao
import com.example.sos.data.offline.Table1
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RoomRepo @Inject constructor(
    private val dao: Dao
) {
    // get all saved location
    fun getAllLocations(): Flow<List<Table1>>{
        return dao.getAllLocations()
    }
}