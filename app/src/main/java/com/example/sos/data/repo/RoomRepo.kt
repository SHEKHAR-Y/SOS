package com.example.sos.data.repo

import com.example.sos.data.offline.Dao
import com.example.sos.data.offline.Table1
import com.example.sos.data.offline.Table2
import com.example.sos.data.offline.Table3
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class RoomRepo @Inject constructor(
    private val dao: Dao
) {
    // get all saved location
    fun getAllLocations(): Flow<List<Table1>>{
        return dao.getAllLocations()
    }

    // insert user information (name)
    suspend fun insertInformation(name: String): Long {
        val data = Table2(name = name)
        val result = dao.insertUser(data)
        return result
    }

    // get user information(name)
    fun getInformation(): Flow<Table2?>{
        return dao.getUserInfo()
    }

    // insert emergency contact
    suspend fun insertEmergencyContact(table3: Table3): Long{
        val result = dao.insertEmergencyContact(table3)
        return result
    }

    // get all emergency contacts
    fun getEmergencyContacts(): Flow<List<Table3>>{
        return dao.getEmergencyContacts()
    }

    // remove emergency contact
    suspend fun removeEmergencyContact(id: Int): Int{
        return dao.removeEmergencyContact(id)
    }
}