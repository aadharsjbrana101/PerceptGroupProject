package com.example.percept.ui.screens.experiments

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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.percept.model.ExperimentCategory
import com.example.percept.model.ExperimentDescriptor
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.model.ModuleType
import com.example.percept.ui.components.PerceptCard
import com.example.percept.ui.components.PerceptGradientButton
import com.example.percept.ui.components.PerceptStatusPill
import com.example.percept.ui.components.PerceptTopBar
import com.example.percept.ui.theme.BorderSubtle
import com.example.percept.ui.theme.CyanButtonGradient
import com.example.percept.ui.theme.CyanPrimary
import com.example.percept.ui.theme.CyanPurpleGradient
import com.example.percept.ui.theme.CyanSurface
import com.example.percept.ui.theme.NavyDeep
import com.example.percept.ui.theme.PurpleButtonGradient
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
import com.example.percept.viewmodel.ExperimentHubViewModel

@Composable
fun ExperimentHubScreen(
    hubViewModel: ExperimentHubViewModel,
    onOpenSettings: () -> Unit,
    onStartExperiment: (ModuleType, ExperimentDifficulty) -> Unit
) {
    val state by hubViewModel.uiState.collectAsStateWithLifecycle()
    var instructionTarget by remember { mutableStateOf<ExperimentDescriptor?>(null) }

    instructionTarget?.let { descriptor ->
        val difficulty = state.selectedDifficulty[descriptor.moduleType] ?: ExperimentDifficulty.STANDARD
        AlertDialog(
            onDismissRequest = { instructionTarget = null },
            containerColor = SurfaceCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(
                    text = "${descriptor.title} Instructions",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = descriptor.shortDescription,
                        style = MaterialTheme.typography.bodySmall.copy(color = CyanPrimary)
                    )
                    descriptor.instructions.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = descriptor.scoreExplanation,
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        instructionTarget = null
                        onStartExperiment(descriptor.moduleType, difficulty)
                    }
                ) {
                    Text("Begin Now", color = CyanPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { instructionTarget = null }) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PerceptTopBar(
            title = "Experiments",
            subtitle = "PERCEPT",
            onActionClick = onOpenSettings
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cognitive Experiments",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Select a practice module and difficulty level.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                    PerceptStatusPill(text = "CALIBRATED")
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChipItem(
                        label = "All (${state.descriptors.size})",
                        selected = state.selectedCategory == null,
                        onClick = { hubViewModel.selectCategory(null) }
                    )
                    ExperimentCategory.entries.forEach { category ->
                        FilterChipItem(
                            label = category.label,
                            selected = state.selectedCategory == category,
                            onClick = { hubViewModel.selectCategory(category) }
                        )
                    }
                }
            }

            item {
                PerceptCard(
                    containerColor = SurfaceCardAlt,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "DAILY SESSION READINESS",
                                style = MaterialTheme.typography.labelSmall.copy(color = CyanPrimary)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Completed ${state.completedModules.size} of 4 Modules",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        PerceptStatusPill(
                            text = "Offline Ready",
                            textColor = SuccessGreen,
                            containerColor = SuccessSurface
                        )
                    }
                }
            }

            items(state.filteredDescriptors, key = { it.moduleType.name }) { descriptor ->
                val isCompleted = descriptor.moduleType in state.completedModules
                val selectedDiff = state.selectedDifficulty[descriptor.moduleType]
                    ?: ExperimentDifficulty.STANDARD
                val bestScore = state.bestScores[descriptor.moduleType]

                ExperimentHubCard(
                    descriptor = descriptor,
                    isCompleted = isCompleted,
                    bestScore = bestScore,
                    selectedDifficulty = selectedDiff,
                    onSelectDifficulty = { diff ->
                        hubViewModel.selectDifficulty(descriptor.moduleType, diff)
                    },
                    onShowInstructions = { instructionTarget = descriptor },
                    onStart = { onStartExperiment(descriptor.moduleType, selectedDiff) }
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "All experiments work offline and save locally without ads.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterChipItem(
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
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (selected) NavyDeep else TextSecondary,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
private fun ExperimentHubCard(
    descriptor: ExperimentDescriptor,
    isCompleted: Boolean,
    bestScore: Int?,
    selectedDifficulty: ExperimentDifficulty,
    onSelectDifficulty: (ExperimentDifficulty) -> Unit,
    onShowInstructions: () -> Unit,
    onStart: () -> Unit
) {
    val (icon, accent, btnBrush, btnTextColor) = when (descriptor.moduleType) {
        ModuleType.REACTION -> Quad(Icons.Rounded.Bolt, CyanPrimary, CyanButtonGradient, NavyDeep)
        ModuleType.MEMORY -> Quad(Icons.Rounded.GridView, PurplePrimary, PurpleButtonGradient, TextPrimary)
        ModuleType.FOCUS -> Quad(Icons.Rounded.CenterFocusStrong, SuccessGreen, CyanButtonGradient, NavyDeep)
        ModuleType.PATTERN -> Quad(Icons.Rounded.Psychology, WarningAmber, CyanPurpleGradient, TextPrimary)
    }

    PerceptCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = descriptor.title,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    PerceptStatusPill(
                        text = descriptor.categoryTag,
                        textColor = accent,
                        containerColor = accent.copy(alpha = 0.14f),
                        borderColor = accent.copy(alpha = 0.35f)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                if (isCompleted) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Completed",
                            tint = SuccessGreen,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = bestScore?.let { "Best: $it" } ?: "Completed",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                } else {
                    Text(
                        text = "Not Started",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = descriptor.estimatedDuration,
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = descriptor.shortDescription,
            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DIFFICULTY:",
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
            )
            ExperimentDifficulty.entries.forEach { diff ->
                val isSelected = diff == selectedDifficulty
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) CyanSurface else SurfaceCardAlt)
                        .border(
                            1.dp,
                            if (isSelected) CyanPrimary else BorderSubtle,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelectDifficulty(diff) }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = diff.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isSelected) CyanPrimary else TextSecondary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .height(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceCardAlt)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                    .clickable(onClick = onShowInstructions)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "Instructions",
                        tint = CyanPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Rules",
                        style = MaterialTheme.typography.labelLarge.copy(color = CyanPrimary)
                    )
                }
            }

            PerceptGradientButton(
                text = descriptor.ctaLabel,
                brush = btnBrush,
                textColor = btnTextColor,
                leadingIcon = Icons.Rounded.PlayArrow,
                height = 46.dp,
                modifier = Modifier.weight(1f),
                onClick = onStart
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
