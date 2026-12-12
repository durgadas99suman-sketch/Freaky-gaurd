package com.example

import android.app.Application
import com.example.data.local.FreakyGuardDatabase
import com.example.data.preferences.GuardPreferences
import com.example.data.repository.GuardRepository
import com.example.service.DetectionOrchestrator
import com.example.service.FlashOverlayManager
import com.example.service.LightningAudioPlayer
import com.example.service.MemeNotifier

class FreakyGuardApp : Application() {
    lateinit var database: FreakyGuardDatabase
        private set

    lateinit var preferences: GuardPreferences
        private set

    lateinit var repository: GuardRepository
        private set

    lateinit var detectionOrchestrator: DetectionOrchestrator
        private set

    override fun onCreate() {
        super.onCreate()
        database = FreakyGuardDatabase.create(this)
        preferences = GuardPreferences(this)
        repository = GuardRepository(
            dao = database.freakyGuardDao(),
            preferences = preferences,
        )

        val audioPlayer = LightningAudioPlayer(this)
        val flashOverlayManager = FlashOverlayManager(this)
        val memeNotifier = MemeNotifier(this).apply { ensureChannel() }

        detectionOrchestrator = DetectionOrchestrator(
            context = this,
            repository = repository,
            audioPlayer = audioPlayer,
            flashOverlayManager = flashOverlayManager,
            memeNotifier = memeNotifier,
        )
    }
}
