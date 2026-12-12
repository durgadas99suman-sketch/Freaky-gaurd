package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.FreakyGuardShieldEmblem
import com.example.ui.viewmodel.GuardUiState
import kotlinx.coroutines.delay

@Composable
fun GuardDashboardScreen(
    state: GuardUiState,
    onToggleProtection: (Boolean) -> Unit,
    onTestDetection: () -> Unit,
    onEnableKeyboard: () -> Unit,
    onSelectKeyboard: () -> Unit,
    onRequestNotifications: () -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onOpenPermissionsInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    var sandboxInput by remember { mutableStateOf("") }
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Hero Shield & Master Protection Toggle
            item {
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = if (state.settings.isProtectionEnabled) {
                                    listOf(primary.copy(alpha = 0.7f), secondary.copy(alpha = 0.25f))
                                } else {
                                    listOf(MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.outline)
                                },
                            ),
                            shape = MaterialTheme.shapes.extraLarge,
                        ),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            FreakyGuardShieldEmblem(
                                isArmed = state.settings.isProtectionEnabled,
                                size = 80.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = stringResource(R.string.tagline),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (state.settings.isProtectionEnabled) {
                                            "Protection Armed"
                                        } else {
                                            "Protection Paused"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (state.settings.isProtectionEnabled) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "${state.keywords.count { it.isEnabled }} active keywords • Local only",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Switch(
                                    checked = state.settings.isProtectionEnabled,
                                    onCheckedChange = onToggleProtection,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                        checkedTrackColor = primary,
                                    ),
                                    modifier = Modifier.testTag("protection_toggle"),
                                )
                            }
                        }
                    }
                }
            }

            // Clean Streak & Strike Counter
            item {
                val streakElapsedMs = (nowMs - state.settings.cleanStreakStartMs).coerceAtLeast(0L)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MetricStatCard(
                        title = "CLEAN STREAK",
                        value = formatDuration(streakElapsedMs),
                        subtitle = "Since last incident",
                        icon = Icons.Filled.Timer,
                        accent = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                    )
                    MetricStatCard(
                        title = "CAUGHT IN 4K",
                        value = "${state.totalStrikes}",
                        subtitle = if (state.totalStrikes == 1) "Total strike" else "Total strikes",
                        icon = Icons.Filled.Warning,
                        accent = if (state.totalStrikes > 0) MaterialTheme.colorScheme.error else secondary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Test Detection Hero CTA
            item {
                Button(
                    onClick = onTestDetection,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("test_detection_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TEST DETECTION SEQUENCE",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            // Keyboard Setup & Permission Checklist
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Security,
                                    contentDescription = null,
                                    tint = secondary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "Keyboard & Alert Setup",
                                    style = MaterialTheme.typography.titleLarge,
                                )
                            }
                            TextButton(
                                onClick = onOpenPermissionsInfo,
                                modifier = Modifier.testTag("why_permissions_button"),
                            ) {
                                Text("Why?")
                            }
                        }

                        SetupStepRow(
                            title = "1. Enable FreakyGuard Keyboard",
                            description = "Turns on our custom InputMethodService in Android settings.",
                            isReady = state.readiness.isKeyboardEnabled,
                            actionLabel = if (state.readiness.isKeyboardEnabled) "Enabled" else "Enable",
                            onAction = onEnableKeyboard,
                            testTag = "enable_keyboard_button",
                        )

                        SetupStepRow(
                            title = "2. Switch Active Keyboard",
                            description = "Only text typed through FreakyGuard Keyboard is checked.",
                            isReady = state.readiness.isKeyboardSelected,
                            actionLabel = if (state.readiness.isKeyboardSelected) "Active" else "Switch",
                            onAction = onSelectKeyboard,
                            testTag = "switch_keyboard_button",
                        )

                        SetupStepRow(
                            title = "3. Meme Alert Notifications",
                            description = "Posts \"YOU FREAKY AHH!!!\" & fallback tap-to-open alert.",
                            isReady = state.readiness.hasNotificationPermission,
                            actionLabel = if (state.readiness.hasNotificationPermission) "Allowed" else "Allow",
                            onAction = onRequestNotifications,
                            testTag = "allow_notifications_button",
                        )

                        SetupStepRow(
                            title = "4. Instant White Flash (Optional)",
                            description = "Display over other apps for instant system white flash.",
                            isReady = state.readiness.hasOverlayPermission,
                            actionLabel = if (state.readiness.hasOverlayPermission) "Granted" else "Grant",
                            onAction = onOpenOverlaySettings,
                            testTag = "grant_overlay_button",
                        )
                    }
                }
            }

            // Local Keyboard Test Sandbox
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Keyboard,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Keyboard Test Box",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Text(
                            text = "Tap below after switching to FreakyGuard Keyboard to test typing without leaving the app.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedTextField(
                            value = sandboxInput,
                            onValueChange = { sandboxInput = it },
                            singleLine = true,
                            placeholder = { Text("Try typing with FreakyGuard Keyboard...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("keyboard_sandbox_input"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SetupStepRow(
    title: String,
    description: String,
    isReady: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = if (isReady) Icons.Filled.CheckCircle else Icons.Filled.Layers,
                contentDescription = null,
                tint = if (isReady) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FilledTonalButton(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag(testTag),
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

private fun formatDuration(elapsedMs: Long): String {
    val totalSeconds = elapsedMs / 1000L
    val days = totalSeconds / 86400L
    val hours = (totalSeconds % 86400L) / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return when {
        days > 0 -> "${days}d ${hours}h"
        hours > 0 -> "${hours}h ${minutes}m"
        else -> "${minutes}m ${seconds}s"
    }
}
