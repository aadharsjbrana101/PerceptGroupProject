package com.example.percept.ui.screens.results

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.percept.model.ExperimentCatalog
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.model.ModuleType
import com.example.percept.ui.components.PerceptBackground
import com.example.percept.ui.components.PerceptCard
import com.example.percept.ui.components.PerceptGradientButton
import com.example.percept.ui.components.PerceptOutlineButton
import com.example.percept.ui.components.PerceptStatusPill
import com.example.percept.ui.components.PerceptTopBar
import com.example.percept.ui.theme.CyanPrimary
import com.example.percept.ui.theme.CyanPurpleGradient
import com.example.percept.ui.theme.CyanSurface
import com.example.percept.ui.theme.ErrorRed
import com.example.percept.ui.theme.PurplePrimary
import com.example.percept.ui.theme.PurpleSurface
import com.example.percept.ui.theme.SuccessGreen
import com.example.percept.ui.theme.SuccessSurface
import com.example.percept.ui.theme.SurfaceCardAlt
import com.example.percept.ui.theme.TextMuted
import com.example.percept.ui.theme.TextPrimary
import com.example.percept.ui.theme.TextSecondary
import com.example.percept.viewmodel.ResultsViewModel

@Composable
fun ExperimentResultsScreen(
    onPlayAgain: (ModuleType, ExperimentDifficulty) -> Unit,
    onOpenPerformanceDashboard: () -> Unit,
    onBackToHub: () -> Unit,
    onBackToHome: () -> Unit,
    viewModel: ResultsViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val result = state.result

    PerceptBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            PerceptTopBar(
                title = "Experiment Results",
                subtitle = "PERCEPT LABS",
                showBackButton = true,
                onBackClick = onBackToHub
            )

            if (result == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No active result selected.", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    PerceptOutlineButton(
                        text = "Return to Experiment Hub",
                        contentColor = CyanPrimary,
                        onClick = onBackToHub
                    )
                }
            } else {
                val descriptor = ExperimentCatalog.byType(result.moduleType)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(CyanSurface)
                                    .border(2.dp, CyanPrimary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = CyanPrimary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Experiment Completed!",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${descriptor.title.uppercase()} • ${result.difficulty.label.uppercase()} SESSION",
                                style = MaterialTheme.typography.labelSmall.copy(color = CyanPrimary)
                            )
                        }
                    }

                    item {
                        PerceptCard(containerColor = SurfaceCardAlt) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "COMPUTED EFFICACY",
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                    )
                                    PerceptStatusPill(
                                        text = result.efficacyBadge,
                                        textColor = PurplePrimary,
                                        containerColor = PurpleSurface
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "SCORE: ${result.score}",
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    ResultMetricCol(
                                        value = "${result.accuracyPercent}%",
                                        label = "Accuracy"
                                    )
                                    ResultMetricCol(
                                        value = result.avgLatencyMs?.let { "$it ms" }
                                            ?: result.summaryMetricLabel,
                                        label = if (result.avgLatencyMs != null) "Avg Latency" else "Outcome"
                                    )
                                    ResultMetricCol(
                                        value = "${result.durationSeconds} s",
                                        label = "Duration"
                                    )
                                }
                            }
                        }
                    }

                    item {
                        PerceptCard {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Rounded.Psychology,
                                    contentDescription = null,
                                    tint = CyanPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "NEURAL FEEDBACK",
                                        style = MaterialTheme.typography.labelSmall.copy(color = CyanPrimary)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = result.feedbackMessage,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(
                                            imageVector = Icons.Rounded.Info,
                                            contentDescription = null,
                                            tint = TextMuted,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = result.scoreExplanation,
                                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        val previous = state.previousResult
                        PerceptCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                                    contentDescription = null,
                                    tint = PurplePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "PREVIOUS ATTEMPT COMPARISON",
                                    style = MaterialTheme.typography.labelSmall.copy(color = PurplePrimary)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            if (previous == null) {
                                Text(
                                    text = "First recorded attempt for ${descriptor.title}. Complete one more session to compare score and accuracy changes.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                )
                            } else {
                                val delta = result.score - previous.score
                                val deltaText = if (delta >= 0) "+$delta pts" else "$delta pts"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Latest: ${result.score} pts (${result.accuracyPercent}%)",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "Previous: ${previous.score} pts (${previous.accuracyPercent}%)",
                                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                        )
                                    }
                                    PerceptStatusPill(
                                        text = deltaText,
                                        textColor = if (delta >= 0) SuccessGreen else ErrorRed,
                                        containerColor = if (delta >= 0) SuccessSurface else SurfaceCardAlt
                                    )
                                }
                            }
                        }
                    }

                    if (result.trialBreakdown.isNotEmpty()) {
                        item {
                            PerceptCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Trial / Round Breakdown",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${result.trialBreakdown.size} SAMPLES",
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    result.trialBreakdown.forEach { item ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (item.isBest) CyanPrimary else TextSecondary
                                                ),
                                                modifier = Modifier.width(64.dp)
                                            )
                                            LinearProgressIndicator(
                                                progress = { item.fraction },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(8.dp)
                                                    .clip(RoundedCornerShape(50)),
                                                color = when {
                                                    !item.isValid -> ErrorRed
                                                    item.isBest -> CyanPrimary
                                                    else -> PurplePrimary
                                                },
                                                trackColor = SurfaceCardAlt
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = item.valueLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (item.isBest) CyanPrimary else TextPrimary,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.width(86.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PerceptGradientButton(
                                text = "PLAY AGAIN",
                                brush = CyanPurpleGradient,
                                textColor = TextPrimary,
                                leadingIcon = Icons.Rounded.Refresh,
                                onClick = { onPlayAgain(result.moduleType, result.difficulty) }
                            )

                            PerceptOutlineButton(
                                text = "VIEW PERFORMANCE DASHBOARD",
                                leadingIcon = Icons.Rounded.AutoGraph,
                                contentColor = CyanPrimary,
                                onClick = onOpenPerformanceDashboard
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                TextButton(onClick = onBackToHub) {
                                    Text("Experiment Hub", color = CyanPrimary)
                                }
                                TextButton(onClick = onBackToHome) {
                                    Text("Back to Home Dashboard", color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultMetricCol(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
        )
    }
}
