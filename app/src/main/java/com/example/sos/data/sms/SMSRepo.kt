package com.example.sos.data.sms

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.telephony.SmsManager
import androidx.core.content.ContextCompat
import com.example.sos.data.offline.Table3

class SMSRepo(
    private val context: Context
) {
    val smsManager = SmsManager.getDefault()

    fun sendSms(locationObject: Location?, emergencyContacts: List<Table3>?) {
        if(locationObject?.latitude == null){
            return
        }
        val isGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED

        if(isGranted) {
            // logic to send sms
            emergencyContacts?.forEach { (id, name, phoneNumber) ->
                smsManager.sendTextMessage(
                    "+91$phoneNumber",
                    null,
                    "Hello, this is a test message.\n" +
                            "Please do not reply to this message.\n" +
                            "location : lang -> ${locationObject.longitude} | lat -> ${locationObject.latitude}",
                    null,
                    null
                )
            }
        } else {
            return
        }
    }
    fun sendUpdated(locationObject: Location?, emergencyContacts: List<Table3>?) {
        val isGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED

        if(isGranted) {
            // logic to send sms
            emergencyContacts?.forEach { (id, name, phoneNumber) ->
                smsManager.sendTextMessage(
                    "+91$phoneNumber",
                    null,
                    "Hello, this is a updated location message.\n" +
                            "Please do not reply to this message.\n" +
                            "location : lang -> ${locationObject?.longitude} | lat -> ${locationObject?.latitude}",
                    null,
                    null
                )
            }
        } else {
            return
        }
    }
}