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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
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
import com.example.percept.ui.theme.CyanPrimary
import com.example.percept.ui.theme.CyanPurpleGradient
import com.example.percept.ui.theme.CyanSurface
import com.example.percept.ui.theme.ErrorRed
import com.example.percept.ui.theme.ErrorSurface
import com.example.percept.ui.theme.PurplePrimary
import com.example.percept.ui.theme.PurpleSurface
import com.example.percept.ui.theme.SuccessGreen
import com.example.percept.ui.theme.SuccessSurface
import com.example.percept.ui.theme.SurfaceCard
import com.example.percept.ui.theme.SurfaceCardAlt
import com.example.percept.ui.theme.TextMuted
import com.example.percept.ui.theme.TextPrimary
import com.example.percept.ui.theme.TextSecondary
import com.example.percept.viewmodel.PatternRecognitionViewModel

@Composable
fun PatternRecognitionScreen(
    difficulty: ExperimentDifficulty,
    hapticsEnabled: Boolean,
    onCompleted: () -> Unit,
    onExit: () -> Unit,
    viewModel: PatternRecognitionViewModel = viewModel()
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
            title = { Text("Exit Pattern Recognition?") },
            text = { Text("Your current puzzle responses will be discarded.") },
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

    val puzzle = state.currentPuzzle

    PerceptBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            PerceptTopBar(
                title = "Pattern Recognition",
                subtitle = "PUZZLE ${state.currentIndex + 1} OF ${state.totalPuzzles}",
                showBackButton = true,
                onBackClick = { showExitConfirm = true }
            )

            if (puzzle != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        PerceptCard(contentPadding = PaddingValues(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PerceptStatusPill(
                                    text = difficulty.label.uppercase(),
                                    textColor = PurplePrimary,
                                    containerColor = PurpleSurface
                                )
                                Text(
                                    text = puzzle.promptLabel,
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                puzzle.sequenceTokens.forEachIndexed { idx, token ->
                                    val isMissing = idx == puzzle.missingIndex
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(62.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isMissing) CyanSurface else SurfaceCardAlt)
                                            .border(
                                                1.5.dp,
                                                if (isMissing) CyanPrimary else BorderSubtle,
                                                RoundedCornerShape(12.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isMissing && state.selectedOption != null) {
                                                state.selectedOption!!
                                            } else {
                                                token
                                            },
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = if (isMissing) CyanPrimary else TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp
                                            ),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "SELECT MISSING ELEMENT",
                            style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            puzzle.options.chunked(2).forEach { rowOptions ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowOptions.forEach { option ->
                                        val isSelected = state.selectedOption == option
                                        val submitted = state.submittedOutcome
                                        val bg = when {
                                            submitted != null && option == submitted.correctOption -> SuccessSurface
                                            submitted != null && isSelected && !submitted.isCorrect -> ErrorSurface
                                            isSelected -> CyanSurface
                                            else -> SurfaceCard
                                        }
                                        val border = when {
                                            submitted != null && option == submitted.correctOption -> SuccessGreen
                                            submitted != null && isSelected && !submitted.isCorrect -> ErrorRed
                                            isSelected -> CyanPrimary
                                            else -> BorderSubtle
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(68.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(bg)
                                                .border(2.dp, border, RoundedCornerShape(14.dp))
                                                .clickable(enabled = state.submittedOutcome == null) {
                                                    if (hapticsEnabled) {
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    }
                                                    viewModel.selectOption(option)
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = option,
                                                style = MaterialTheme.typography.titleLarge.copy(
                                                    color = if (isSelected) CyanPrimary else TextPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        state.submittedOutcome?.let { outcome ->
                            PerceptCard(
                                containerColor = if (outcome.isCorrect) SuccessSurface else ErrorSurface,
                                borderColor = if (outcome.isCorrect) SuccessGreen else ErrorRed,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (outcome.isCorrect) {
                                            Icons.Rounded.CheckCircle
                                        } else {
                                            Icons.Rounded.ErrorOutline
                                        },
                                        contentDescription = null,
                                        tint = if (outcome.isCorrect) SuccessGreen else ErrorRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.size(10.dp))
                                    Column {
                                        Text(
                                            text = if (outcome.isCorrect) {
                                                "Correct Pattern!"
                                            } else {
                                                "Expected ${outcome.correctOption}"
                                            },
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = if (outcome.isCorrect) SuccessGreen else ErrorRed
                                            )
                                        )
                                        Text(
                                            text = puzzle.ruleExplanation,
                                            style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        (state.saveError ?: state.validationMessage)?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed),
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }

                        PerceptGradientButton(
                            text = "SUBMIT ANSWER",
                            brush = CyanPurpleGradient,
                            textColor = TextPrimary,
                            leadingIcon = Icons.Rounded.Check,
                            enabled = state.submittedOutcome == null,
                            onClick = { viewModel.submitAnswer(onCompleted) }
                        )

                        TextButton(
                            onClick = { showExitConfirm = true },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text("Abort Pattern Session", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                        }
                    }
                }
            }
        }
    }
}
