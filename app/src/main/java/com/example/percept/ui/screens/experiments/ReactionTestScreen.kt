package com.example.percept.ui.screens.experiments

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.ui.components.PerceptBackground
import com.example.percept.ui.components.PerceptCard
import com.example.percept.ui.components.PerceptGradientButton
import com.example.percept.ui.components.PerceptStatusPill
import com.example.percept.ui.components.PerceptTopBar
import com.example.percept.ui.theme.BorderSubtle
import com.example.percept.ui.theme.CyanButtonGradient
import com.example.percept.ui.theme.CyanPrimary
import com.example.percept.ui.theme.CyanSurface
import com.example.percept.ui.theme.ErrorRed
import com.example.percept.ui.theme.ErrorSurface
import com.example.percept.ui.theme.NavyDeep
import com.example.percept.ui.theme.SuccessGreen
import com.example.percept.ui.theme.SurfaceCard
import com.example.percept.ui.theme.SurfaceCardAlt
import com.example.percept.ui.theme.TextMuted
import com.example.percept.ui.theme.TextPrimary
import com.example.percept.ui.theme.TextSecondary
import com.example.percept.ui.theme.WarningAmber
import com.example.percept.viewmodel.ReactionPhase
import com.example.percept.viewmodel.ReactionTestViewModel

@Composable
fun ReactionTestScreen(
    difficulty: ExperimentDifficulty,
    hapticsEnabled: Boolean,
    onCompleted: () -> Unit,
    onExit: () -> Unit,
    viewModel: ReactionTestViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    var showExitConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(difficulty) {
        viewModel.startSession(difficulty)
    }

    BackHandler {
        showExitConfirm = true
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = SurfaceCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Abort Reaction Session?") },
            text = { Text("Your current in-progress trials will not be saved.") },
            confirmButton = {
                TextButton(onClick = { showExitConfirm = false; onExit() }) {
                    Text("Exit", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text("Continue", color = CyanPrimary)
                }
            }
        )
    }

    val ringColor by animateColorAsState(
        targetValue = when (state.phase) {
            ReactionPhase.STIMULUS_ACTIVE -> CyanPrimary
            ReactionPhase.FALSE_START -> ErrorRed
            ReactionPhase.TRIAL_FEEDBACK -> SuccessGreen
            ReactionPhase.PAUSED -> WarningAmber
            ReactionPhase.WAITING_FOR_STIMULUS -> SurfaceCardAlt
        },
        label = "reactionRingColor"
    )

    val handleTap = {
        if (hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        viewModel.onStimulusTap(onCompleted)
    }

    PerceptBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            PerceptTopBar(
                title = "Active Experiment Session",
                subtitle = "PERCEPT LABS",
                showBackButton = true,
                onBackClick = { showExitConfirm = true }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showExitConfirm = true },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceCard)
                                    .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextSecondary)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Reaction Velocity", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${difficulty.label} • TRIAL ${state.currentTrial}/${state.totalTrials}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = CyanPrimary)
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PerceptStatusPill(text = "LIVE")
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = viewModel::togglePause,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceCard)
                                    .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                            ) {
                                Icon(
                                    imageVector = if (state.phase == ReactionPhase.PAUSED) {
                                        Icons.Rounded.PlayArrow
                                    } else {
                                        Icons.Rounded.Pause
                                    },
                                    contentDescription = "Pause",
                                    tint = TextPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    PerceptCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (state.phase == ReactionPhase.FALSE_START) {
                                    Icons.Rounded.WarningAmber
                                } else {
                                    Icons.Rounded.Bolt
                                },
                                contentDescription = null,
                                tint = if (state.phase == ReactionPhase.FALSE_START) ErrorRed else CyanPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = when (state.phase) {
                                    ReactionPhase.WAITING_FOR_STIMULUS ->
                                        "Wait for the neon field to surge, then tap immediately."
                                    ReactionPhase.STIMULUS_ACTIVE ->
                                        "STIMULUS ACTIVE — TAP NOW!"
                                    ReactionPhase.FALSE_START ->
                                        "False start! Do not tap before the signal appears."
                                    ReactionPhase.TRIAL_FEEDBACK ->
                                        "Recorded ${state.lastReactionMs ?: 0} ms — preparing next trial..."
                                    ReactionPhase.PAUSED ->
                                        "Session paused. Tap Play to resume."
                                },
                                style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(230.dp)
                            .shadow(
                                elevation = if (state.phase == ReactionPhase.STIMULUS_ACTIVE) 24.dp else 6.dp,
                                shape = CircleShape,
                                ambientColor = ringColor,
                                spotColor = ringColor
                            )
                            .clip(CircleShape)
                            .background(
                                when (state.phase) {
                                    ReactionPhase.STIMULUS_ACTIVE -> CyanPrimary.copy(alpha = 0.22f)
                                    ReactionPhase.FALSE_START -> ErrorSurface
                                    else -> SurfaceCard
                                }
                            )
                            .border(4.dp, ringColor, CircleShape)
                            .clickable(
                                enabled = state.phase == ReactionPhase.WAITING_FOR_STIMULUS ||
                                    state.phase == ReactionPhase.STIMULUS_ACTIVE,
                                onClick = handleTap
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = when (state.phase) {
                                    ReactionPhase.STIMULUS_ACTIVE -> CyanPrimary
                                    ReactionPhase.FALSE_START -> ErrorRed
                                    else -> TextSecondary
                                },
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = when (state.phase) {
                                    ReactionPhase.WAITING_FOR_STIMULUS -> "WAIT..."
                                    ReactionPhase.STIMULUS_ACTIVE -> "TAP NOW!"
                                    ReactionPhase.FALSE_START -> "TOO EARLY!"
                                    ReactionPhase.TRIAL_FEEDBACK -> "${state.lastReactionMs ?: 0} ms"
                                    ReactionPhase.PAUSED -> "PAUSED"
                                },
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = when (state.phase) {
                                        ReactionPhase.STIMULUS_ACTIVE -> CyanPrimary
                                        ReactionPhase.FALSE_START -> ErrorRed
                                        ReactionPhase.TRIAL_FEEDBACK -> SuccessGreen
                                        else -> TextPrimary
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.2.sp
                                ),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "False starts: ${state.falseStarts}",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.saveError?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    PerceptCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "PRECEDING IMPULSE",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                            )
                            Text(
                                text = state.lastReactionMs?.let { "$it ms" } ?: "Awaiting trial",
                                style = MaterialTheme.typography.labelMedium.copy(color = CyanPrimary)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { state.completedTrials.size.toFloat() / state.totalTrials },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = CyanPrimary,
                            trackColor = SurfaceCardAlt
                        )
                    }

                    PerceptGradientButton(
                        text = if (state.phase == ReactionPhase.STIMULUS_ACTIVE) {
                            "TAP SCREEN NOW"
                        } else {
                            "STIMULUS TAP PAD"
                        },
                        brush = CyanButtonGradient,
                        textColor = NavyDeep,
                        enabled = state.phase == ReactionPhase.WAITING_FOR_STIMULUS ||
                            state.phase == ReactionPhase.STIMULUS_ACTIVE,
                        onClick = handleTap
                    )

                    TextButton(
                        onClick = { showExitConfirm = true },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = "Abort Session Calibration",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )
                    }
                }
            }
        }
    }
}
