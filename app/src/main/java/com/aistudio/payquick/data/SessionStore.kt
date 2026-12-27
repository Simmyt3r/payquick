package com.aistudio.payquick.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.payquickPrefs: DataStore<Preferences> by preferencesDataStore(name = "payquick_session")

class SessionStore(private val context: Context) {
    private val keyUserId = stringPreferencesKey("active_user_id")
    private val keyBalanceHidden = booleanPreferencesKey("balance_hidden")

    val activeUserId: Flow<String?> = context.payquickPrefs.data.map { it[keyUserId] }
    val balanceHidden: Flow<Boolean> = context.payquickPrefs.data.map { it[keyBalanceHidden] ?: false }

    suspend fun setActiveUserId(userId: String?) {
        context.payquickPrefs.edit { prefs ->
            if (userId == null) prefs.remove(keyUserId) else prefs[keyUserId] = userId
        }
    }

    suspend fun setBalanceHidden(hidden: Boolean) {
        context.payquickPrefs.edit { prefs ->
            prefs[keyBalanceHidden] = hidden
        }
    }
}
