package com.example.ime

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.KeyboardCapslock
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

enum class ShiftMode {
    OFF,
    ONCE,
    CAPS_LOCK,
}

enum class KeyboardLayer {
    ALPHA,
    SYMBOLS_PRIMARY,
    SYMBOLS_SECONDARY,
}

private val QWERTY_ROW_1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
private val QWERTY_ROW_2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
private val QWERTY_ROW_3 = listOf("z", "x", "c", "v", "b", "n", "m")

private val SYMBOLS_1_ROW_1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
private val SYMBOLS_1_ROW_2 = listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/")
private val SYMBOLS_1_ROW_3 = listOf("*", "\"", "'", ":", ";", "!", "?")

private val SYMBOLS_2_ROW_1 = listOf("~", "`", "|", "•", "√", "π", "÷", "×", "¶", "∆")
private val SYMBOLS_2_ROW_2 = listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\")
private val SYMBOLS_2_ROW_3 = listOf("%", "©", "®", "™", "✓", "[", "]")

@Composable
fun FreakyGuardKeyboardView(
    isProtectionArmed: Boolean,
    isSensitiveField: Boolean,
    hapticsEnabled: Boolean,
    isSearchAction: Boolean,
    onCommitChar: (String) -> Unit,
    onBackspace: () -> Unit,
    onEnter: () -> Unit,
    onOpenApp: () -> Unit,
) {
    var shiftMode by remember { mutableStateOf(ShiftMode.OFF) }
    var layer by remember { mutableStateOf(KeyboardLayer.ALPHA) }
    var lastShiftTapMs by remember { mutableStateOf(0L) }

    val view = LocalView.current
    fun performTapHaptic() {
        if (hapticsEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }

    val surfaceBg = MaterialTheme.colorScheme.background
    val keyBg = MaterialTheme.colorScheme.surfaceContainer
    val specialKeyBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val outline = MaterialTheme.colorScheme.outline

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(surfaceBg)
            .navigationBarsPadding()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Guard Status Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val (badgeColor, badgeIcon, badgeText) = when {
                isSensitiveField -> Triple(
                    MaterialTheme.colorScheme.tertiary,
                    Icons.Filled.Lock,
                    "PASSWORD SHIELDED • NOT INSPECTED",
                )
                isProtectionArmed -> Triple(
                    primary,
                    Icons.Filled.Bolt,
                    "FREAKYGUARD ARMED • LOCAL ONLY",
                )
                else -> Triple(
                    MaterialTheme.colorScheme.onSurfaceVariant,
                    Icons.Filled.PauseCircle,
                    "PROTECTION PAUSED",
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(badgeColor.copy(alpha = 0.14f))
                    .border(1.dp, badgeColor.copy(alpha = 0.35f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Icon(
                    imageVector = badgeIcon,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = CircleShape,
                color = specialKeyBg,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        performTapHaptic()
                        onOpenApp()
                    }
                    .semantics { contentDescription = "Open FreakyGuard Settings" },
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "Open FreakyGuard",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(6.dp)
                        .size(16.dp),
                )
            }
        }

        // Keyboard Rows
        when (layer) {
            KeyboardLayer.ALPHA -> {
                // Row 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    QWERTY_ROW_1.forEach { key ->
                        val label = if (shiftMode != ShiftMode.OFF) key.uppercase() else key
                        CharKeyButton(
                            label = label,
                            keyBg = keyBg,
                            outline = outline,
                            onClick = {
                                performTapHaptic()
                                onCommitChar(label)
                                if (shiftMode == ShiftMode.ONCE) shiftMode = ShiftMode.OFF
                            },
                        )
                    }
                }

                // Row 2
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    QWERTY_ROW_2.forEach { key ->
                        val label = if (shiftMode != ShiftMode.OFF) key.uppercase() else key
                        CharKeyButton(
                            label = label,
                            keyBg = keyBg,
                            outline = outline,
                            onClick = {
                                performTapHaptic()
                                onCommitChar(label)
                                if (shiftMode == ShiftMode.ONCE) shiftMode = ShiftMode.OFF
                            },
                        )
                    }
                }

                // Row 3
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    SpecialIconKeyButton(
                        icon = Icons.Filled.KeyboardCapslock,
                        contentDesc = "Shift",
                        weight = 1.45f,
                        bgColor = when (shiftMode) {
                            ShiftMode.OFF -> specialKeyBg
                            ShiftMode.ONCE -> primary.copy(alpha = 0.25f)
                            ShiftMode.CAPS_LOCK -> primary
                        },
                        tintColor = when (shiftMode) {
                            ShiftMode.OFF -> MaterialTheme.colorScheme.onSurface
                            ShiftMode.ONCE -> primary
                            ShiftMode.CAPS_LOCK -> MaterialTheme.colorScheme.onPrimary
                        },
                        onClick = {
                            performTapHaptic()
                            val now = System.currentTimeMillis()
                            shiftMode = when {
                                shiftMode == ShiftMode.CAPS_LOCK -> ShiftMode.OFF
                                shiftMode == ShiftMode.ONCE && now - lastShiftTapMs < 400L -> ShiftMode.CAPS_LOCK
                                shiftMode == ShiftMode.ONCE -> ShiftMode.OFF
                                else -> ShiftMode.ONCE
                            }
                            lastShiftTapMs = now
                        },
                    )

                    QWERTY_ROW_3.forEach { key ->
                        val label = if (shiftMode != ShiftMode.OFF) key.uppercase() else key
                        CharKeyButton(
                            label = label,
                            keyBg = keyBg,
                            outline = outline,
                            onClick = {
                                performTapHaptic()
                                onCommitChar(label)
                                if (shiftMode == ShiftMode.ONCE) shiftMode = ShiftMode.OFF
                            },
                        )
                    }

                    RepeatableBackspaceKeyButton(
                        bgColor = specialKeyBg,
                        onBackspace = {
                            performTapHaptic()
                            onBackspace()
                        },
                    )
                }
            }

            KeyboardLayer.SYMBOLS_PRIMARY, KeyboardLayer.SYMBOLS_SECONDARY -> {
                val row1 = if (layer == KeyboardLayer.SYMBOLS_PRIMARY) SYMBOLS_1_ROW_1 else SYMBOLS_2_ROW_1
                val row2 = if (layer == KeyboardLayer.SYMBOLS_PRIMARY) SYMBOLS_1_ROW_2 else SYMBOLS_2_ROW_2
                val row3 = if (layer == KeyboardLayer.SYMBOLS_PRIMARY) SYMBOLS_1_ROW_3 else SYMBOLS_2_ROW_3

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    row1.forEach { symbol ->
                        CharKeyButton(
                            label = symbol,
                            keyBg = keyBg,
                            outline = outline,
                            onClick = {
                                performTapHaptic()
                                onCommitChar(symbol)
                            },
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    row2.forEach { symbol ->
                        CharKeyButton(
                            label = symbol,
                            keyBg = keyBg,
                            outline = outline,
                            onClick = {
                                performTapHaptic()
                                onCommitChar(symbol)
                            },
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    SpecialTextKeyButton(
                        label = if (layer == KeyboardLayer.SYMBOLS_PRIMARY) "=\\<" else "?123",
                        weight = 1.45f,
                        bgColor = specialKeyBg,
                        textColor = secondary,
                        onClick = {
                            performTapHaptic()
                            layer = if (layer == KeyboardLayer.SYMBOLS_PRIMARY) {
                                KeyboardLayer.SYMBOLS_SECONDARY
                            } else {
                                KeyboardLayer.SYMBOLS_PRIMARY
                            }
                        },
                    )

                    row3.forEach { symbol ->
                        CharKeyButton(
                            label = symbol,
                            keyBg = keyBg,
                            outline = outline,
                            onClick = {
                                performTapHaptic()
                                onCommitChar(symbol)
                            },
                        )
                    }

                    RepeatableBackspaceKeyButton(
                        bgColor = specialKeyBg,
                        onBackspace = {
                            performTapHaptic()
                            onBackspace()
                        },
                    )
                }
            }
        }

        // Bottom Row (?123 / ABC, comma, spacebar, period, enter/search)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SpecialTextKeyButton(
                label = if (layer == KeyboardLayer.ALPHA) "?123" else "ABC",
                weight = 1.45f,
                bgColor = specialKeyBg,
                textColor = MaterialTheme.colorScheme.onSurface,
                onClick = {
                    performTapHaptic()
                    layer = if (layer == KeyboardLayer.ALPHA) {
                        KeyboardLayer.SYMBOLS_PRIMARY
                    } else {
                        KeyboardLayer.ALPHA
                    }
                },
            )

            CharKeyButton(
                label = ",",
                keyBg = specialKeyBg,
                outline = outline,
                weight = 0.9f,
                onClick = {
                    performTapHaptic()
                    onCommitChar(",")
                },
            )

            // Spacebar
            val spaceInteraction = remember { MutableInteractionSource() }
            val spacePressed by spaceInteraction.collectIsPressedAsState()
            Box(
                modifier = Modifier
                    .weight(4.3f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (spacePressed) primary.copy(alpha = 0.22f) else keyBg)
                    .border(1.dp, outline.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = spaceInteraction,
                        indication = null,
                    ) {
                        performTapHaptic()
                        onCommitChar(" ")
                    }
                    .semantics { contentDescription = "Space" },
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.SpaceBar,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "FreakyGuard",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            CharKeyButton(
                label = ".",
                keyBg = specialKeyBg,
                outline = outline,
                weight = 0.9f,
                onClick = {
                    performTapHaptic()
                    onCommitChar(".")
                },
            )

            SpecialIconKeyButton(
                icon = if (isSearchAction) Icons.Filled.Search else Icons.AutoMirrored.Filled.KeyboardReturn,
                contentDesc = if (isSearchAction) "Search" else "Enter",
                weight = 1.55f,
                bgColor = primary,
                tintColor = MaterialTheme.colorScheme.onPrimary,
                onClick = {
                    performTapHaptic()
                    onEnter()
                },
            )
        }
    }
}

@Composable
private fun RowScope.CharKeyButton(
    label: String,
    keyBg: Color,
    outline: Color,
    weight: Float = 1f,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val highlight = MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .weight(weight)
            .height(46.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (pressed) highlight.copy(alpha = 0.28f) else keyBg)
            .border(
                width = 1.dp,
                color = if (pressed) highlight else outline.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun RowScope.SpecialTextKeyButton(
    label: String,
    weight: Float,
    bgColor: Color,
    textColor: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .height(46.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
        )
    }
}

@Composable
private fun RowScope.SpecialIconKeyButton(
    icon: ImageVector,
    contentDesc: String,
    weight: Float,
    bgColor: Color,
    tintColor: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .height(46.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .semantics { contentDescription = contentDesc },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = tintColor,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun RowScope.RepeatableBackspaceKeyButton(
    bgColor: Color,
    onBackspace: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    LaunchedEffect(pressed) {
        if (pressed) {
            delay(380L)
            while (pressed) {
                onBackspace()
                delay(65L)
            }
        }
    }

    Box(
        modifier = Modifier
            .weight(1.45f)
            .height(46.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (pressed) MaterialTheme.colorScheme.errorContainer else bgColor)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onBackspace,
            )
            .semantics { contentDescription = "Backspace" },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Backspace,
            contentDescription = "Backspace",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp),
        )
    }
}
