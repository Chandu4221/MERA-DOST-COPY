package com.meradost.libs.dataStore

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
    fun getStringPreferenceKey(key: String): String?

    /**
     * Removes a preference key.
     *
     * @param key - The key of the preference to remove.
     * */
    suspend fun removePreferenceKey(key: String)

    /**
     * Check if preference key exists
     * @param key - The key of the preference to check.
     * */
    suspend fun hasPreferenceKey(key: String): Boolean


    /**
     * Clears all preferences.
     * */
    suspend fun clearPreferences()
}