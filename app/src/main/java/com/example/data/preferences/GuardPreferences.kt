package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.guardDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "freakyguard_settings"
)

data class GuardSettings(
    val isProtectionEnabled: Boolean = true,
    val isSoundEnabled: Boolean = true,
    val soundVolume: Float = 0.90f,
    val isHapticsEnabled: Boolean = true,
    val cleanStreakStartMs: Long = 0L,
)

class GuardPreferences(private val context: Context) {
    private object Keys {
        val PROTECTION_ENABLED = booleanPreferencesKey("protection_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val CLEAN_STREAK_START_MS = longPreferencesKey("clean_streak_start_ms")
        val STARTER_SEEDED = booleanPreferencesKey("starter_seeded")
    }

    val settingsFlow: Flow<GuardSettings> = context.guardDataStore.data.map { prefs ->
        GuardSettings(
            isProtectionEnabled = prefs[Keys.PROTECTION_ENABLED] ?: true,
            isSoundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            soundVolume = (prefs[Keys.SOUND_VOLUME] ?: 0.90f).coerceIn(0f, 1f),
            isHapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            cleanStreakStartMs = prefs[Keys.CLEAN_STREAK_START_MS] ?: 0L,
        )
    }

    suspend fun ensureInitialized(nowMs: Long = System.currentTimeMillis()): Boolean {
        var needsSeed = false
        context.guardDataStore.edit { prefs ->
            if ((prefs[Keys.CLEAN_STREAK_START_MS] ?: 0L) == 0L) {
                prefs[Keys.CLEAN_STREAK_START_MS] = nowMs
            }
            if (prefs[Keys.STARTER_SEEDED] != true) {
                prefs[Keys.STARTER_SEEDED] = true
                needsSeed = true
            }
        }
        return needsSeed
    }

    suspend fun setProtectionEnabled(enabled: Boolean) {
        context.guardDataStore.edit { it[Keys.PROTECTION_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.guardDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setSoundVolume(volume: Float) {
        context.guardDataStore.edit { it[Keys.SOUND_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.guardDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun resetCleanStreak(nowMs: Long = System.currentTimeMillis()) {
        context.guardDataStore.edit { it[Keys.CLEAN_STREAK_START_MS] = nowMs }
    }
}
