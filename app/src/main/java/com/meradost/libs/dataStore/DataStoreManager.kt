package com.meradost.libs.dataStore

import kotlinx.coroutines.flow.Flow

/**
 * Interface for managing data store preferences.
 *
 * */
interface DataStoreManager {
    /**
     * saves a string preference key with the given value.
     *
     * @param key - The key of the preference to save.
     * @param value - The value to save for the preference.
     * */
    suspend fun saveStringPreferenceKey(key: String, value: String)

    /**
     * Retrieves a string preference key as a Flow.
     *
     * @param key - The key of the preference to retrieve.
     * @return A Flow emitting the string value of the preference.
     * */
    fun getStringPreferenceKey(key: String): Flow<String?>

    /**
     * Removes a preference key.
     *
     * @param key - The key of the preference to remove.
     * */
    suspend fun removePreferenceKey(key: String)

    /**
     * Clears all preferences.
     * */
    suspend fun clearPreferences()
}