package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.FreakyGuardApp
import com.example.data.local.KeywordEntity
import com.example.data.local.StrikeEntity
import com.example.data.preferences.GuardSettings
import com.example.util.SystemReadinessStatus
import com.example.util.SystemSetupHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GuardUiState(
    val settings: GuardSettings = GuardSettings(),
    val keywords: List<KeywordEntity> = emptyList(),
    val strikes: List<StrikeEntity> = emptyList(),
    val totalStrikes: Int = 0,
    val readiness: SystemReadinessStatus = SystemReadinessStatus(),
    val keywordSearchQuery: String = "",
    val keywordFeedbackMessage: String? = null,
)

class FreakyGuardViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as FreakyGuardApp
    private val repository = app.repository
    private val orchestrator = app.detectionOrchestrator

    private val readinessFlow = MutableStateFlow(SystemSetupHelper.getReadinessStatus(application))
    private val searchQueryFlow = MutableStateFlow("")
    private val feedbackMessageFlow = MutableStateFlow<String?>(null)

    private val coreDataFlow = combine(
        repository.settingsFlow,
        repository.keywordsFlow,
        repository.strikesFlow,
        repository.strikeCountFlow,
    ) { settings, keywords, strikes, totalStrikes ->
        CoreDataBundle(settings, keywords, strikes, totalStrikes)
    }

    val uiState: StateFlow<GuardUiState> = combine(
        coreDataFlow,
        readinessFlow,
        searchQueryFlow,
        feedbackMessageFlow,
    ) { core, readiness, query, feedback ->
        GuardUiState(
            settings = core.settings,
            keywords = core.keywords,
            strikes = core.strikes,
            totalStrikes = core.totalStrikes,
            readiness = readiness,
            keywordSearchQuery = query,
            keywordFeedbackMessage = feedback,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GuardUiState(readiness = readinessFlow.value),
    )

    fun refreshReadiness() {
        readinessFlow.value = SystemSetupHelper.getReadinessStatus(getApplication())
    }

    fun setProtectionEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setProtectionEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setSoundVolume(volume: Float) {
        viewModelScope.launch { repository.setSoundVolume(volume) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    fun previewLightningSound() {
        val settings = uiState.value.settings
        val volume = if (settings.isSoundEnabled) settings.soundVolume else 0.75f
        orchestrator.audioPlayer.play(volume)
    }

    fun testDetection() {
        orchestrator.triggerDetection(
            matchedKeyword = "test_trigger",
            isTest = true,
            allowBackgroundLaunch = true,
        )
    }

    fun updateKeywordSearch(query: String) {
        searchQueryFlow.value = query
    }

    fun addKeyword(term: String) {
        viewModelScope.launch {
            val result = repository.addKeyword(term)
            feedbackMessageFlow.value = result.fold(
                onSuccess = { "Added \"${term.trim().lowercase()}\"" },
                onFailure = { it.message ?: "Could not add keyword." },
            )
        }
    }

    fun clearFeedbackMessage() {
        feedbackMessageFlow.value = null
    }

    fun setKeywordEnabled(id: Long, enabled: Boolean) {
        viewModelScope.launch { repository.setKeywordEnabled(id, enabled) }
    }

    fun deleteKeyword(id: Long) {
        viewModelScope.launch { repository.deleteKeyword(id) }
    }

    fun restoreStarterKeywords() {
        viewModelScope.launch {
            repository.restoreStarterKeywords()
            feedbackMessageFlow.value = "Starter keywords restored."
        }
    }

    fun clearHistory(resetStreak: Boolean) {
        viewModelScope.launch { repository.clearHistory(resetStreak = resetStreak) }
    }

    private data class CoreDataBundle(
        val settings: GuardSettings,
        val keywords: List<KeywordEntity>,
        val strikes: List<StrikeEntity>,
        val totalStrikes: Int,
    )
}
