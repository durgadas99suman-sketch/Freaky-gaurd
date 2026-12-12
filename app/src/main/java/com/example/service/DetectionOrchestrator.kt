package com.example.service

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.local.StrikeEntity
import com.example.data.repository.GuardRepository
import com.example.ui.punishment.PunishmentActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DetectionOrchestrator(
    private val context: Context,
    private val repository: GuardRepository,
    val audioPlayer: LightningAudioPlayer,
    val flashOverlayManager: FlashOverlayManager,
    val memeNotifier: MemeNotifier,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile
    private var lastTriggerAtMs: Long = 0L

    fun triggerDetection(
        matchedKeyword: String,
        isTest: Boolean = false,
        allowBackgroundLaunch: Boolean = true,
    ) {
        val now = System.currentTimeMillis()
        if (!isTest && now - lastTriggerAtMs < 2500L) {
            return
        }
        lastTriggerAtMs = now

        val settings = repository.currentSettings.value
        val source = if (isTest) StrikeEntity.SOURCE_TEST else StrikeEntity.SOURCE_KEYBOARD

        // 1. Play attached lightning sound with audio focus & configured volume
        if (settings.isSoundEnabled) {
            audioPlayer.play(settings.soundVolume)
        }

        // 2. Alert vibration if haptics enabled
        if (settings.isHapticsEnabled) {
            triggerAlertHaptic()
        }

        // 3. Optional system-wide white flash overlay (falls back gracefully to in-app flash)
        flashOverlayManager.triggerWhiteFlash()

        // 4. Record strike locally & fire notification + Android-compliant foreground launch
        scope.launch {
            val strikeId = repository.recordStrike(
                matchedKeyword = matchedKeyword,
                source = source,
            )

            memeNotifier.showCaughtNotification(
                strikeId = strikeId,
                matchedKeyword = matchedKeyword,
                isTest = isTest,
            )

            if (allowBackgroundLaunch) {
                launchPunishmentScreenSafely(
                    strikeId = strikeId,
                    matchedKeyword = matchedKeyword,
                    isTest = isTest,
                )
            }
        }
    }

    private fun launchPunishmentScreenSafely(
        strikeId: Long,
        matchedKeyword: String,
        isTest: Boolean,
    ) {
        val intent = PunishmentActivity.createIntent(
            context = context,
            strikeId = strikeId,
            matchedKeyword = matchedKeyword,
            isTest = isTest,
        ).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
        }
        try {
            // On Android 10+, background activity launches from a service may be restricted
            // unless overlay permission or foreground exemption applies. When restricted,
            // MemeNotifier already guarantees a tap-to-open notification for the user.
            context.startActivity(intent)
        } catch (_: Exception) {
            // Notification remains posted as the compliant user-initiated launch fallback.
        }
    }

    private fun triggerAlertHaptic() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                manager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 75, 40, 120), -1)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(longArrayOf(0, 75, 40, 120), -1)
            }
        } catch (_: Exception) {
        }
    }
}
