package com.adit.nurquran.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userDataStore by preferencesDataStore(name = "nurquran_preferences")

class UserPreferences(private val context: Context) {
    private val tasbihKey = intPreferencesKey("tasbih_count")
    val tasbihCount: Flow<Int> = context.userDataStore.data.map { it[tasbihKey] ?: 0 }

    suspend fun incrementTasbih() {
        context.userDataStore.edit { prefs -> prefs[tasbihKey] = (prefs[tasbihKey] ?: 0) + 1 }
    }

    suspend fun resetTasbih() {
        context.userDataStore.edit { it[tasbihKey] = 0 }
    }
}
