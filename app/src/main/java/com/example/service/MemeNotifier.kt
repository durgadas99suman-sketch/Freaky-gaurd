package com.example.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ui.punishment.PunishmentActivity

class MemeNotifier(private val context: Context) {
    companion object {
        const val CHANNEL_ID = "freakyguard_alerts"
        private const val NOTIFICATION_ID = 4040
    }

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.notification_channel_description)
                enableVibration(true)
                enableLights(true)
                lightColor = 0xFFFF6D00.toInt()
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showCaughtNotification(strikeId: Long, matchedKeyword: String, isTest: Boolean) {
        ensureChannel()
        if (!hasNotificationPermission()) return

        val intent = PunishmentActivity.createIntent(
            context = context,
            strikeId = strikeId,
            matchedKeyword = matchedKeyword,
            isTest = isTest,
        )

        val pendingIntent = PendingIntent.getActivity(
            context,
            strikeId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_lightning)
            .setColor(0xFFFF6D00.toInt())
            .setContentTitle(context.getString(R.string.punishment_headline))
            .setContentText("CAUGHT IN 4K 💀 Tap to report to FreakyGuard.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("CAUGHT IN 4K 💀 Flagged keyword \"$matchedKeyword\" detected locally. Tap to confess.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
        }
    }
}
