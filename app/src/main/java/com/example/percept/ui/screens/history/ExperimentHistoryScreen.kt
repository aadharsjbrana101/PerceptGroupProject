package com.example.percept.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.percept.model.ExperimentCatalog
import com.example.percept.model.ExperimentResult
import com.example.percept.model.ModuleType
import com.example.percept.ui.components.PerceptCard
import com.example.percept.ui.components.PerceptOutlineButton
import com.example.percept.ui.components.PerceptStatusPill
import com.example.percept.ui.components.PerceptTopBar
import com.example.percept.ui.theme.BorderSubtle
import com.example.percept.ui.theme.CyanPrimary
import com.example.percept.ui.theme.CyanSurface
import com.example.percept.ui.theme.ErrorRed
import com.example.percept.ui.theme.NavyDeep
import com.example.percept.ui.theme.PurplePrimary
import com.example.percept.ui.theme.PurpleSurface
import com.example.percept.ui.theme.SuccessGreen
import com.example.percept.ui.theme.SuccessSurface
import com.example.percept.ui.theme.SurfaceCard
import com.example.percept.ui.theme.SurfaceCardAlt
import com.example.percept.ui.theme.TextMuted
import com.example.percept.ui.theme.TextPrimary
import com.example.percept.ui.theme.TextSecondary
import com.example.percept.ui.theme.WarningAmber
import com.example.percept.viewmodel.HistoryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ExperimentHistoryScreen(
    onOpenSettings: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenResultDetail: (ExperimentResult) -> Unit,
    onStartExperiments: () -> Unit,
    viewModel: HistoryViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<ExperimentResult?>(null) }

    pendingDelete?.let { target ->
        val title = ExperimentCatalog.byType(target.moduleType).title
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = SurfaceCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Delete Saved Result?") },
            text = {
                Text("Remove $title (${target.score} pts) from your saved experiment history?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteResult(target.id)
                        pendingDelete = null
                    }
                ) {
                    Text("Delete", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel", color = CyanPrimary)
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PerceptTopBar(
            title = "Telemetry History",
            subtitle = "PERCEPT",
            onActionClick = onOpenSettings
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Experiment History",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Complete record of your past trials and sessions.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                    PerceptStatusPill(text = "${state.totalSavedCount} TOTAL")
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HistoryFilterChip(
                        label = "All (${state.totalSavedCount})",
                        selected = state.selectedFilter == null,
                        onClick = { viewModel.selectFilter(null) }
                    )
                    ModuleType.entries.forEach { module ->
                        val shortLabel = when (module) {
                            ModuleType.REACTION -> "Reaction"
                            ModuleType.MEMORY -> "Memory"
                            ModuleType.FOCUS -> "Focus"
                            ModuleType.PATTERN -> "Pattern"
                        }
                        HistoryFilterChip(
                            label = shortLabel,
                            selected = state.selectedFilter == module,
                            onClick = { viewModel.selectFilter(module) }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(SurfaceCard)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                            .clickable(onClick = viewModel::toggleSortOrder)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = null,
                            tint = CyanPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sort: ${state.sortOrder.label}",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(CyanSurface)
                            .clickable(onClick = onOpenAnalytics)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoGraph,
                            contentDescription = null,
                            tint = CyanPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Analytics",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = CyanPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            state.latestComparisonPair?.let { (latest, previous) ->
                item {
                    val delta = latest.score - previous.score
                    PerceptCard(
                        containerColor = SurfaceCardAlt,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                                contentDescription = null,
                                tint = PurplePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "LATEST VS PREVIOUS",
                                style = MaterialTheme.typography.labelSmall.copy(color = PurplePrimary)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Latest ${latest.score} pts vs Previous ${previous.score} pts",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                            )
                            PerceptStatusPill(
                                text = if (delta >= 0) "+$delta pts" else "$delta pts",
                                textColor = if (delta >= 0) SuccessGreen else ErrorRed,
                                containerColor = if (delta >= 0) SuccessSurface else SurfaceCard
                            )
                        }
                    }
                }
            }

            if (state.items.isEmpty()) {
                item {
                    PerceptCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = CyanPrimary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No Saved Attempts Yet",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Complete any cognitive experiment and your local results will be saved here.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            PerceptOutlineButton(
                                text = "Open Experiment Hub",
                                contentColor = CyanPrimary,
                                onClick = onStartExperiments
                            )
                        }
                    }
                }
            } else {
                items(state.items, key = { it.id }) { item ->
                    HistoryResultCard(
                        result = item,
                        onOpen = {
                            viewModel.openResult(item)
                            onOpenResultDetail(item)
                        },
                        onDelete = { pendingDelete = item }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) CyanPrimary else SurfaceCard)
            .border(1.dp, if (selected) CyanPrimary else BorderSubtle, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (selected) NavyDeep else TextSecondary,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
private fun HistoryResultCard(
    result: ExperimentResult,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val descriptor = ExperimentCatalog.byType(result.moduleType)
    val dateLabel = remember(result.timestampMillis) {
        SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
            .format(Date(result.timestampMillis))
    }
    val (icon, tint) = when (result.moduleType) {
        ModuleType.REACTION -> Icons.Rounded.Bolt to CyanPrimary
        ModuleType.MEMORY -> Icons.Rounded.GridView to PurplePrimary
        ModuleType.FOCUS -> Icons.Rounded.CenterFocusStrong to SuccessGreen
        ModuleType.PATTERN -> Icons.Rounded.Psychology to WarningAmber
    }

    PerceptCard(onClick = onOpen) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(tint.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = descriptor.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${result.score} pts",
                        style = MaterialTheme.typography.titleMedium.copy(color = CyanPrimary)
                    )
                    Text(
                        text = result.difficulty.label,
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete Result",
                        tint = TextMuted,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${result.summaryMetricLabel} • Accuracy ${result.accuracyPercent}% • ${result.durationSeconds}s",
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
            )
            PerceptStatusPill(
                text = result.efficacyBadge,
                textColor = tint,
                containerColor = tint.copy(alpha = 0.12f),
                borderColor = tint.copy(alpha = 0.35f)
            )
        }
    }
}
