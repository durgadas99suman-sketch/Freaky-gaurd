package com.example.util

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat
import com.example.ime.FreakyGuardImeService

data class SystemReadinessStatus(
    val isKeyboardEnabled: Boolean = false,
    val isKeyboardSelected: Boolean = false,
    val hasNotificationPermission: Boolean = false,
    val hasOverlayPermission: Boolean = false,
)

object SystemSetupHelper {
    fun getReadinessStatus(context: Context): SystemReadinessStatus {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val expectedComponent = ComponentName(context, FreakyGuardImeService::class.java)
        val expectedFull = expectedComponent.flattenToString()
        val expectedShort = expectedComponent.flattenToShortString()

        val isEnabled = try {
            imm.enabledInputMethodList.any { info ->
                info.component == expectedComponent ||
                    info.id == expectedFull ||
                    info.id == expectedShort
            }
        } catch (_: Exception) {
            false
        }

        val activeId = try {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        } catch (_: Exception) {
            null
        }
        val isSelected = activeId == expectedFull || activeId == expectedShort

        val hasNotifications = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        val hasOverlay = Settings.canDrawOverlays(context)

        return SystemReadinessStatus(
            isKeyboardEnabled = isEnabled,
            isKeyboardSelected = isSelected,
            hasNotificationPermission = hasNotifications,
            hasOverlayPermission = hasOverlay,
        )
    }

    fun openKeyboardEnableSettings(context: Context) {
        val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun showKeyboardPicker(context: Context) {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showInputMethodPicker()
    }

    fun openOverlayPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}"),
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
