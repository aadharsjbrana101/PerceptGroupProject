package com.example.percept.ui.screens.experiments

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.percept.domain.FocusColorTag
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.ui.components.PerceptBackground
import com.example.percept.ui.components.PerceptCard
import com.example.percept.ui.components.PerceptStatusPill
import com.example.percept.ui.components.PerceptTopBar
import com.example.percept.ui.theme.BorderSubtle
import com.example.percept.ui.theme.CyanPrimary
import com.example.percept.ui.theme.ErrorRed
import com.example.percept.ui.theme.ErrorSurface
import com.example.percept.ui.theme.PurplePrimary
import com.example.percept.ui.theme.SuccessGreen
import com.example.percept.ui.theme.SuccessSurface
import com.example.percept.ui.theme.SurfaceCard
import com.example.percept.ui.theme.SurfaceCardAlt
import com.example.percept.ui.theme.TealAccent
import com.example.percept.ui.theme.TextMuted
import com.example.percept.ui.theme.TextPrimary
import com.example.percept.ui.theme.TextSecondary
import com.example.percept.ui.theme.WarningAmber
import com.example.percept.viewmodel.FocusFinderViewModel

@Composable
fun FocusFinderScreen(
    difficulty: ExperimentDifficulty,
    hapticsEnabled: Boolean,
    onCompleted: () -> Unit,
    onExit: () -> Unit,
    viewModel: FocusFinderViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    var showExitConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(difficulty) {
        viewModel.startSession(difficulty, onCompleted)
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
            title = { Text("Exit Focus Finder?") },
            text = { Text("Your current attention session will be discarded.") },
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

    val board = state.board

    PerceptBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            PerceptTopBar(
                title = "Focus Finder",
                subtitle = "ROUND ${state.roundNumber} OF ${state.totalRounds}",
                showBackButton = true,
                onBackClick = { showExitConfirm = true }
            )

            if (board != null) {
                val foundTargets = board.cells.count { it.isTarget && it.isFound }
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
                                text = "TIMER: ${state.secondsRemaining}s",
                                textColor = if (state.secondsRemaining <= 5) ErrorRed else CyanPrimary,
                                containerColor = if (state.secondsRemaining <= 5) ErrorSurface else SurfaceCardAlt
                            )
                            Text(
                                text = "Targets: $foundTargets/${board.targetCount} • Errors: ${state.falseTapsThisRound}",
                                style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = board.ruleText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = focusColor(board.targetColor),
                                fontWeight = FontWeight.Bold
                            )
                        )
                        state.statusFeedback?.let { feedback ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = feedback,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (state.lastWrongCellId != null) ErrorRed else SuccessGreen
                                )
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val rows = board.cells.chunked(board.columns)
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { cell ->
                                    val isWrongFlash = state.lastWrongCellId == cell.id
                                    val bg = when {
                                        cell.isFound -> SuccessSurface
                                        isWrongFlash -> ErrorSurface
                                        else -> SurfaceCard
                                    }
                                    val border = when {
                                        cell.isFound -> SuccessGreen
                                        isWrongFlash -> ErrorRed
                                        else -> BorderSubtle
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(bg)
                                            .border(1.5.dp, border, RoundedCornerShape(12.dp))
                                            .semantics {
                                                contentDescription = if (cell.isFound) {
                                                    "Matched ${cell.colorTag.label} ${cell.shape.displayName}"
                                                } else {
                                                    "${cell.colorTag.label} ${cell.shape.displayName}"
                                                }
                                            }
                                            .clickable(enabled = !cell.isFound) {
                                                if (hapticsEnabled) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                                viewModel.onCellTap(cell)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (cell.isFound) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Found",
                                                tint = SuccessGreen,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        } else {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = cell.shape.symbol,
                                                    fontSize = if (board.columns >= 5) 18.sp else 22.sp,
                                                    color = focusColor(cell.colorTag)
                                                )
                                                Text(
                                                    text = cell.colorTag.label.first().toString(),
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = TextSecondary,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    state.saveError?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed),
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }

                    TextButton(
                        onClick = { showExitConfirm = true },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = "Abort Focus Session",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )
                    }
                }
            }
        }
    }
}

private fun focusColor(tag: FocusColorTag): Color = when (tag) {
    FocusColorTag.CYAN -> CyanPrimary
    FocusColorTag.PURPLE -> PurplePrimary
    FocusColorTag.TEAL -> TealAccent
    FocusColorTag.AMBER -> WarningAmber
}
