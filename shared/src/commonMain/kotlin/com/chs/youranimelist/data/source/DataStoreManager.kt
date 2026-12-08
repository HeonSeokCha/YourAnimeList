package com.chs.youranimelist.data.source

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.chs.youranimelist.data.model.LoadQuality
import com.chs.youranimelist.util.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class DataStorePrefManager(
    val dataStore: DataStore<Preferences>
) {
    suspend fun putQuality(loadQuality: LoadQuality) {
        dataStore.edit { preferences ->
            val prefKey = stringPreferencesKey(Constants.PREF_KEY_LOAD_QUALITY)
            preferences[prefKey] = loadQuality.name
        }
    }

    fun getQuality(): Flow<LoadQuality> = dataStore.data
        .catch { e ->
            emit(emptyPreferences())
        }.map { preferences ->
            val prefKey = stringPreferencesKey(Constants.PREF_KEY_LOAD_QUALITY)
            val value = preferences[prefKey] ?: LoadQuality.MEDIUM.name
            LoadQuality.valueOf(value)
        }
}
