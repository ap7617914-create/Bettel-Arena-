package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "battle_arena_prefs")

class SessionPreferences(private val context: Context) {

    private object Keys {
        val LOGGED_IN_USER_ID = longPreferencesKey("logged_in_user_id")
        val MATCH_ALERTS = booleanPreferencesKey("match_alerts")
        val ROOM_SOUND = booleanPreferencesKey("room_sound")
    }

    val loggedInUserId: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[Keys.LOGGED_IN_USER_ID]?.takeIf { it > 0L }
    }

    val matchAlertsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.MATCH_ALERTS] ?: true
    }

    val roomSoundEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ROOM_SOUND] ?: true
    }

    suspend fun setLoggedInUserId(userId: Long?) {
        context.dataStore.edit { prefs ->
            if (userId == null) {
                prefs.remove(Keys.LOGGED_IN_USER_ID)
            } else {
                prefs[Keys.LOGGED_IN_USER_ID] = userId
            }
        }
    }

    suspend fun setMatchAlerts(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MATCH_ALERTS] = enabled
        }
    }

    suspend fun setRoomSound(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ROOM_SOUND] = enabled
        }
    }
}
