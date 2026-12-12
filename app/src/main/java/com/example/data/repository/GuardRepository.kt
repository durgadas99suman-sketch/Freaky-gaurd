package com.example.data.repository

import com.example.data.local.FreakyGuardDao
import com.example.data.local.FreakyGuardDatabase
import com.example.data.local.KeywordEntity
import com.example.data.local.StrikeEntity
import com.example.data.preferences.GuardPreferences
import com.example.data.preferences.GuardSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GuardRepository(
    private val dao: FreakyGuardDao,
    private val preferences: GuardPreferences,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val keywordsFlow: Flow<List<KeywordEntity>> = dao.observeKeywords()
    val strikesFlow: Flow<List<StrikeEntity>> = dao.observeStrikes()
    val strikeCountFlow: Flow<Int> = dao.observeStrikeCount()
    val settingsFlow: Flow<GuardSettings> = preferences.settingsFlow

    val activeKeywordTerms: StateFlow<List<String>> = dao.observeKeywords()
        .map { list -> list.filter { it.isEnabled }.map { it.term.lowercase().trim() }.filter { it.isNotEmpty() } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    val currentSettings: StateFlow<GuardSettings> = preferences.settingsFlow
        .stateIn(scope, SharingStarted.Eagerly, GuardSettings())

    init {
        scope.launch {
            val shouldSeed = preferences.ensureInitialized()
            if (shouldSeed && dao.getKeywordCount() == 0) {
                restoreStarterKeywords()
            }
        }
    }

    suspend fun addKeyword(rawTerm: String): Result<Unit> {
        val normalized = rawTerm.trim().lowercase().replace(Regex("\\s+"), " ")
        if (normalized.length < 2) {
            return Result.failure(IllegalArgumentException("Enter at least 2 characters."))
        }
        val insertedId = dao.insertKeyword(
            KeywordEntity(term = normalized, isEnabled = true, isStarter = false)
        )
        return if (insertedId == -1L) {
            Result.failure(IllegalStateException("\"$normalized\" is already in your keyword list."))
        } else {
            Result.success(Unit)
        }
    }

    suspend fun setKeywordEnabled(id: Long, enabled: Boolean) {
        dao.setKeywordEnabled(id, enabled)
    }

    suspend fun deleteKeyword(id: Long) {
        dao.deleteKeywordById(id)
    }

    suspend fun restoreStarterKeywords() {
        val entities = FreakyGuardDatabase.STARTER_KEYWORDS.map { term ->
            KeywordEntity(term = term, isEnabled = true, isStarter = true)
        }
        dao.insertKeywords(entities)
    }

    suspend fun recordStrike(matchedKeyword: String, source: String): Long {
        preferences.resetCleanStreak()
        return dao.insertStrike(
            StrikeEntity(
                matchedKeyword = matchedKeyword,
                timestamp = System.currentTimeMillis(),
                apologized = false,
                source = source,
            )
        )
    }

    suspend fun markStrikeApologized(strikeId: Long) {
        if (strikeId > 0L) {
            dao.markStrikeApologized(strikeId)
        }
    }

    suspend fun clearHistory(resetStreak: Boolean = false) {
        dao.clearAllStrikes()
        if (resetStreak) {
            preferences.resetCleanStreak()
        }
    }

    suspend fun setProtectionEnabled(enabled: Boolean) = preferences.setProtectionEnabled(enabled)
    suspend fun setSoundEnabled(enabled: Boolean) = preferences.setSoundEnabled(enabled)
    suspend fun setSoundVolume(volume: Float) = preferences.setSoundVolume(volume)
    suspend fun setHapticsEnabled(enabled: Boolean) = preferences.setHapticsEnabled(enabled)
}
