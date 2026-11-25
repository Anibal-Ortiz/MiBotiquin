package com.inryukan.mibotiquin.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPreferencesStore: DataStore<Preferences> by preferencesDataStore(
    name = "mibotiquin_prefs"
)

class UserPreferencesDataStore(private val context: Context) {

    private val isProKey = booleanPreferencesKey("is_pro")

    val isPro: Flow<Boolean> = context.userPreferencesStore.data.map { it[isProKey] ?: false }

    suspend fun setIsPro(value: Boolean) {
        context.userPreferencesStore.edit { preferences ->
            preferences[isProKey] = value
        }
    }
}
