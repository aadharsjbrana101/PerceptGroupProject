package com.example.percept.ui.screens.analytics

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.percept.model.AnalyticsTimeRange
import com.example.percept.model.ExperimentCatalog
import com.example.percept.model.ModuleType
import com.example.percept.ui.components.PerceptBackground
import com.example.percept.ui.components.PerceptCard
import com.example.percept.ui.components.PerceptGradientButton
import com.example.percept.ui.components.PerceptStatusPill
import com.example.percept.ui.components.PerceptTopBar
import com.example.percept.ui.theme.BorderSubtle
import com.example.percept.ui.theme.CyanPrimary
import com.example.percept.ui.theme.CyanPurpleGradient
import com.example.percept.ui.theme.NavyDeep
import com.example.percept.ui.theme.PurplePrimary
import com.example.percept.ui.theme.SuccessGreen
import com.example.percept.ui.theme.SurfaceCard
import com.example.percept.ui.theme.SurfaceCardAlt
import com.example.percept.ui.theme.TextMuted
import com.example.percept.ui.theme.TextPrimary
import com.example.percept.ui.theme.TextSecondary
import com.example.percept.ui.theme.WarningAmber
import com.example.percept.viewmodel.ChartPoint
import com.example.percept.viewmodel.PerformanceViewModel

@Composable
fun PerformanceDashboardScreen(
    onNavigateBack: () -> Unit,
    onStartPrescribedSession: (ModuleType) -> Unit,
    viewModel: PerformanceViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    PerceptBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            PerceptTopBar(
                title = "Cognitive Analytics",
                subtitle = "PERFORMANCE DASHBOARD",
                showBackButton = true,
                onBackClick = onNavigateBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = "Track your growth and baseline metrics across all experiments.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnalyticsTimeRange.entries.forEach { range ->
                            val selected = state.selectedRange == range
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) CyanPrimary else SurfaceCard)
                                    .border(
                                        1.dp,
                                        if (selected) CyanPrimary else BorderSubtle,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { viewModel.selectTimeRange(range) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = range.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (selected) NavyDeep else TextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AnalyticsStatCard(
                                modifier = Modifier.weight(1f),
                                title = "EXPERIMENTS",
                                value = state.totalExperiments.toString(),
                                icon = Icons.Rounded.Science,
                                accent = CyanPrimary
                            )
                            AnalyticsStatCard(
                                modifier = Modifier.weight(1f),
                                title = "ACCURACY",
                                value = "${state.averageAccuracy}%",
                                icon = Icons.Rounded.CenterFocusStrong,
                                accent = SuccessGreen
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AnalyticsStatCard(
                                modifier = Modifier.weight(1f),
                                title = "REACTION SPEED",
                                value = state.bestReactionMs?.let { "$it ms" } ?: "N/A",
                                icon = Icons.Rounded.Bolt,
                                accent = WarningAmber
                            )
                            AnalyticsStatCard(
                                modifier = Modifier.weight(1f),
                                title = "AVG SCORE",
                                value = "${state.averageScore} pts",
                                icon = Icons.Rounded.AutoGraph,
                                accent = PurplePrimary
                            )
                        }
                    }
                }

                item {
                    PerceptCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Score Progression", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Daily average score trend",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                )
                            }
                            if (state.chartPoints.isNotEmpty()) {
                                val minS = state.chartPoints.minOf { it.score }
                                val maxS = state.chartPoints.maxOf { it.score }
                                PerceptStatusPill(text = "$minS .. $maxS")
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (state.chartPoints.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Complete at least one experiment to view your progress chart.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                )
                            }
                        } else {
                            ProgressLineChart(points = state.chartPoints)
                        }
                    }
                }

                item {
                    PerceptCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Skill Scores (Personal Best)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "BENCHMARK (1000)",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            state.skillScores.forEach { row ->
                                val barColor = when (row.moduleType) {
                                    ModuleType.REACTION -> CyanPrimary
                                    ModuleType.MEMORY -> PurplePrimary
                                    ModuleType.FOCUS -> SuccessGreen
                                    ModuleType.PATTERN -> WarningAmber
                                }
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = row.title,
                                            style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                                        )
                                        Text(
                                            text = if (row.bestScore > 0) "${row.bestScore}" else "—",
                                            style = MaterialTheme.typography.labelMedium.copy(color = barColor)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    LinearProgressIndicator(
                                        progress = { (row.bestScore / 1000f).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = barColor,
                                        trackColor = SurfaceCardAlt
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    val strongestTitle = state.strongestModule?.let { ExperimentCatalog.byType(it).title }
                        ?: "Not Enough Data Yet"
                    val recDescriptor = ExperimentCatalog.byType(state.recommendedModule)

                    PerceptCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Psychology,
                                contentDescription = null,
                                tint = CyanPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cognitive Diagnostics", style = MaterialTheme.typography.titleMedium)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        PerceptCard(
                            containerColor = SurfaceCardAlt,
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Text(
                                text = "STRONGEST ATTRIBUTE",
                                style = MaterialTheme.typography.labelSmall.copy(color = CyanPrimary)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strongestTitle,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        PerceptCard(
                            containerColor = SurfaceCardAlt,
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Text(
                                text = "RECOMMENDED PROTOCOL",
                                style = MaterialTheme.typography.labelSmall.copy(color = PurplePrimary)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = recDescriptor.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = recDescriptor.shortDescription,
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        PerceptGradientButton(
                            text = "Start Prescribed Session",
                            brush = CyanPurpleGradient,
                            textColor = TextPrimary,
                            leadingIcon = Icons.Rounded.PlayArrow,
                            onClick = { onStartPrescribedSession(state.recommendedModule) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsStatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color
) {
    PerceptCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
    }
}

@Composable
private fun ProgressLineChart(points: List<ChartPoint>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            val minVal = 0f
            val maxVal = 1000f
            val stepX = if (points.size > 1) size.width / (points.size - 1) else 0f

            listOf(0.25f, 0.5f, 0.75f).forEach { frac ->
                val y = size.height * frac
                drawLine(
                    color = BorderSubtle,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.5f
                )
            }

            val coords = points.mapIndexed { idx, pt ->
                val x = if (points.size == 1) size.width / 2f else idx * stepX
                val normalized = ((pt.score - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
                val y = size.height - (normalized * size.height)
                Offset(x, y)
            }

            if (coords.size > 1) {
                val path = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        lineTo(coords[i].x, coords[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = CyanPrimary,
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
            }

            coords.forEach { center ->
                drawCircle(
                    color = CyanPrimary,
                    radius = 9f,
                    center = center
                )
                drawCircle(
                    color = NavyDeep,
                    radius = 4f,
                    center = center
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                )
            }
        }
    }
}
