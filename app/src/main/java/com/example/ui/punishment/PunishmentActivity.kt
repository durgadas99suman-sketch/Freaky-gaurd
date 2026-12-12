package com.example.ui.punishment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.FreakyGuardApp
import com.example.R
import com.example.ui.components.LightningBackdropCanvas
import com.example.ui.theme.FreakyGuardTheme
import kotlinx.coroutines.launch

class PunishmentActivity : ComponentActivity() {
    companion object {
        private const val EXTRA_STRIKE_ID = "extra_strike_id"
        private const val EXTRA_KEYWORD = "extra_keyword"
        private const val EXTRA_IS_TEST = "extra_is_test"

        fun createIntent(
            context: Context,
            strikeId: Long,
            matchedKeyword: String,
            isTest: Boolean,
        ): Intent = Intent(context, PunishmentActivity::class.java).apply {
            putExtra(EXTRA_STRIKE_ID, strikeId)
            putExtra(EXTRA_KEYWORD, matchedKeyword)
            putExtra(EXTRA_IS_TEST, isTest)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val strikeId = intent.getLongExtra(EXTRA_STRIKE_ID, -1L)
        val matchedKeyword = intent.getStringExtra(EXTRA_KEYWORD) ?: "flagged"
        val isTest = intent.getBooleanExtra(EXTRA_IS_TEST, false)
        val app = application as FreakyGuardApp

        setContent {
            FreakyGuardTheme {
                PunishmentScreen(
                    matchedKeyword = matchedKeyword,
                    isTest = isTest,
                    onSubmitApology = {
                        lifecycleScope.launch {
                            app.repository.markStrikeApologized(strikeId)
                        }
                    },
                    onReturnToPrevious = { finish() },
                )
            }
        }
    }
}

@Composable
fun PunishmentScreen(
    matchedKeyword: String,
    isTest: Boolean,
    onSubmitApology: () -> Unit,
    onReturnToPrevious: () -> Unit,
) {
    val flashAlpha = remember { Animatable(1.0f) }
    var apologyText by remember { mutableStateOf("I'll behave") }
    var apologized by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        flashAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        )
    }

    BackHandler(enabled = apologized) {
        onReturnToPrevious()
    }

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val errorColor = MaterialTheme.colorScheme.error

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LightningBackdropCanvas(
            accentColor = if (apologized) primary else errorColor,
            secondaryColor = secondary,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (apologized) primary.copy(alpha = 0.16f) else errorColor.copy(alpha = 0.18f),
                    modifier = Modifier.border(
                        1.dp,
                        if (apologized) primary.copy(alpha = 0.5f) else errorColor.copy(alpha = 0.6f),
                        RoundedCornerShape(50),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (apologized) Icons.Filled.Visibility else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = if (apologized) secondary else errorColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (isTest) "TEST INTERVENTION • \"$matchedKeyword\"" else "TRIGGERED • \"$matchedKeyword\"",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (apologized) secondary else errorColor,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                AnimatedContent(
                    targetState = apologized,
                    transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                    label = "punishment_state",
                ) { hasApologized ->
                    if (!hasApologized) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = "Lightning Alert",
                                tint = secondary,
                                modifier = Modifier.size(64.dp),
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = stringResource(R.string.punishment_headline),
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center,
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = stringResource(R.string.punishment_subtitle),
                                style = MaterialTheme.typography.headlineMedium,
                                color = primary,
                                textAlign = TextAlign.Center,
                            )

                            Spacer(modifier = Modifier.height(28.dp))

                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                ),
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large),
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = "OFFICIAL APOLOGY STATEMENT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedTextField(
                                        value = apologyText,
                                        onValueChange = { apologyText = it },
                                        singleLine = true,
                                        label = { Text("Your Apology (FreakyGuard only)") },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = primary,
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                            focusedLabelColor = primary,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("apology_text_field"),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    if (apologyText.isBlank()) {
                                        apologyText = "I'll behave"
                                    }
                                    apologized = true
                                    onSubmitApology()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp)
                                    .testTag("behave_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.punishment_apology_button),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Apology Accepted",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(68.dp),
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = stringResource(R.string.punishment_after_apology),
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("watching_message"),
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Your apology has been logged locally. Your clean streak starts fresh right now.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )

                            Spacer(modifier = Modifier.height(32.dp))

                            OutlinedButton(
                                onClick = onReturnToPrevious,
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("return_previous_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = stringResource(R.string.punishment_return_button),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Brief full-screen white flash on entry
        if (flashAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = flashAlpha.value)),
            )
        }
    }
}
