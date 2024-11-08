package com.meradost.libs.dataStore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

/**
 * Implementation class of the DataStoreManager.
 * @param dataStore - DataStore instance for managing preferences. Injected by Dagger Hilt.
 *
 * @see DataStoreManager - Interface for managing data store preferences.
 * @See com.meradost.di.libs.dataStore.PreferencesDataStoreModule - Dagger Hilt module for providing the DataStore instance.
 * */
class DataStoreManagerImpl @Inject constructor(private val dataStore: DataStore<Preferences>) :
    DataStoreManager {

    override suspend fun saveStringPreferenceKey(key: String, value: String) {
        val dataStorePreferenceKey = stringPreferencesKey(key)
        dataStore.edit { settings ->
            settings[dataStorePreferenceKey] = value
        }
    }

    override fun getStringPreferenceKey(key: String): String? {
        val dataStorePreferenceKey = stringPreferencesKey(key)
        val preferences = dataStore.data.map {
            it[dataStorePreferenceKey]
        }
        return runBlocking {
            preferences.first()
        }
    }

    override suspend fun hasPreferenceKey(key: String): Boolean {
        val dataStorePreferenceKey = stringPreferencesKey(key)
        return dataStore.data.first().contains(dataStorePreferenceKey)
    }

    override suspend fun removePreferenceKey(key: String) {
        val dataStorePreferenceKey = stringPreferencesKey(key)
        dataStore.edit {
            if (it.contains(dataStorePreferenceKey)) {
                it.remove(dataStorePreferenceKey)
            }
        }
    }

    override suspend fun clearPreferences() {
        dataStore.edit {
            it.clear()
        }
    }

}