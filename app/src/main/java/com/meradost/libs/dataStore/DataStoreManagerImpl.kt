package com.meradost.libs.dataStore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.meradost.config.AppConstants

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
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

    override fun getStringPreferenceKey(key: String): Flow<String?> {
        val dataStorePreferenceKey = stringPreferencesKey(key)
        val preferences = dataStore.data.map {
            it[dataStorePreferenceKey]
        }
        return preferences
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
        val dataStorePreferenceKey = stringPreferencesKey(AppConstants.ACCESS_TOKEN_KEY)

        dataStore.edit {
            if (it.contains(dataStorePreferenceKey)) {
                it.remove(dataStorePreferenceKey)
            }
            it.clear()
        }
    }

}