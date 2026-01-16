package com.example.sos.data.repo

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    val ENTRY_KEY = booleanPreferencesKey("Entry_key")

    val EntryFlow: Flow<Boolean> = dataStore.data
        .catch { e ->
            emit(emptyPreferences())
        }
        .map { preferences ->
            preferences[ENTRY_KEY] ?: false
        }

    suspend fun setEntry(entry: Boolean){
        dataStore.edit { preferences ->
            preferences[ENTRY_KEY] = entry
        }
    }
}