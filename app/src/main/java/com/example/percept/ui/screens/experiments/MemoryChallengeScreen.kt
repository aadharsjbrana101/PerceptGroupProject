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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.ui.components.PerceptBackground
import com.example.percept.ui.components.PerceptCard
import com.example.percept.ui.components.PerceptGradientButton
import com.example.percept.ui.components.PerceptStatusPill
import com.example.percept.ui.components.PerceptTopBar
import com.example.percept.ui.theme.BorderSubtle
import com.example.percept.ui.theme.CyanPrimary
import com.example.percept.ui.theme.CyanPurpleGradient
import com.example.percept.ui.theme.CyanSurface
import com.example.percept.ui.theme.ErrorRed
import com.example.percept.ui.theme.PurplePrimary
import com.example.percept.ui.theme.PurpleSurface
import com.example.percept.ui.theme.SuccessGreen
import com.example.percept.ui.theme.SuccessSurface
import com.example.percept.ui.theme.SurfaceCard
import com.example.percept.ui.theme.SurfaceCardAlt
import com.example.percept.ui.theme.TextMuted
import com.example.percept.ui.theme.TextPrimary
import com.example.percept.ui.theme.TextSecondary
import com.example.percept.viewmodel.MemoryChallengeViewModel
import com.example.percept.viewmodel.MemoryPhase

@Composable
fun MemoryChallengeScreen(
    difficulty: ExperimentDifficulty,
    hapticsEnabled: Boolean,
    onCompleted: () -> Unit,
    onExit: () -> Unit,
    viewModel: MemoryChallengeViewModel = viewModel()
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
            title = { Text("Exit Memory Challenge?") },
            text = { Text("Your current round progress will not be scored.") },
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

    PerceptBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            PerceptTopBar(
                title = "Memory Challenge",
                subtitle = "ROUND ${state.roundNumber} OF ${state.totalRounds}",
                showBackButton = true,
                onBackClick = { showExitConfirm = true }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                PerceptCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PerceptStatusPill(
                            text = when (state.phase) {
                                MemoryPhase.OBSERVING -> "OBSERVE SEQUENCE"
                                MemoryPhase.RECALLING -> "RECALL SEQUENCE"
                                MemoryPhase.ROUND_FEEDBACK -> "EVALUATING"
                            },
                            textColor = when (state.phase) {
                                MemoryPhase.OBSERVING -> PurplePrimary
                                MemoryPhase.RECALLING -> CyanPrimary
                                MemoryPhase.ROUND_FEEDBACK -> SuccessGreen
                            },
                            containerColor = when (state.phase) {
                                MemoryPhase.OBSERVING -> PurpleSurface
                                MemoryPhase.RECALLING -> CyanSurface
                                MemoryPhase.ROUND_FEEDBACK -> SuccessSurface
                            }
                        )
                        Text(
                            text = "${state.userSelections.size}/${state.expectedSequence.size} tiles",
                            style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when (state.phase) {
                            MemoryPhase.OBSERVING ->
                                "Watch carefully as ${state.expectedSequence.size} tiles illuminate in order."
                            MemoryPhase.RECALLING ->
                                "Sequence hidden! Tap the ${state.expectedSequence.size} tiles in the exact order shown."
                            MemoryPhase.ROUND_FEEDBACK -> {
                                val out = state.lastOutcome
                                if (out?.exactMatch == true) {
                                    "Exact sequence recalled (${out.correctCount}/${out.totalCount})!"
                                } else {
                                    "Recalled ${out?.correctCount ?: 0}/${out?.totalCount ?: 0} positions correctly."
                                }
                            }
                        },
                        style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val gridSize = state.gridSize
                    for (row in 0 until gridSize) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (col in 0 until gridSize) {
                                val cellIndex = row * gridSize + col
                                val isObservedGlow = state.phase == MemoryPhase.OBSERVING &&
                                    state.activeHighlightedCell == cellIndex
                                val recallPosition = state.userSelections.indexOf(cellIndex)
                                val isSelected = recallPosition >= 0

                                val tileColor by animateColorAsState(
                                    targetValue = when {
                                        isObservedGlow -> CyanPrimary
                                        isSelected -> PurplePrimary.copy(alpha = 0.35f)
                                        else -> SurfaceCard
                                    },
                                    label = "memoryTileColor"
                                )
                                val borderColor = when {
                                    isObservedGlow -> CyanPrimary
                                    isSelected -> PurplePrimary
                                    else -> BorderSubtle
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(tileColor)
                                        .border(2.dp, borderColor, RoundedCornerShape(14.dp))
                                        .semantics {
                                            contentDescription = if (isSelected) {
                                                "Tile ${cellIndex + 1}, selected as step ${recallPosition + 1}"
                                            } else {
                                                "Tile ${cellIndex + 1}"
                                            }
                                        }
                                        .clickable(enabled = state.phase == MemoryPhase.RECALLING) {
                                            if (hapticsEnabled) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                            viewModel.onTileTap(cellIndex)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Text(
                                            text = "${recallPosition + 1}",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                color = TextPrimary,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    (state.saveError ?: state.validationMessage)?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed),
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceCardAlt)
                                .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                                .clickable(enabled = state.phase == MemoryPhase.RECALLING) {
                                    viewModel.undoLastSelection()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Undo,
                                    contentDescription = "Undo",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Undo", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceCardAlt)
                                .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                                .clickable(enabled = state.phase == MemoryPhase.RECALLING) {
                                    viewModel.clearSelections()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Refresh,
                                    contentDescription = "Clear",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Clear", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    PerceptGradientButton(
                        text = if (state.phase == MemoryPhase.OBSERVING) {
                            "WATCH SEQUENCE..."
                        } else {
                            "SUBMIT RECALL"
                        },
                        brush = CyanPurpleGradient,
                        textColor = TextPrimary,
                        leadingIcon = Icons.Rounded.Check,
                        enabled = state.phase == MemoryPhase.RECALLING,
                        onClick = { viewModel.submitRecall(onCompleted) }
                    )

                    TextButton(
                        onClick = { showExitConfirm = true },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Abort Session", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                    }
                }
            }
        }
    }
}
