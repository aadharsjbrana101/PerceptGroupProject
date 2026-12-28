package com.example.percept.ui.screens.dashboard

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.percept.model.CognitiveModuleSummary
import com.example.percept.model.FeaturedProtocol
import com.example.percept.model.ModuleType
import com.example.percept.model.SessionRecord
import com.example.percept.model.UserProfile
import com.example.percept.ui.components.PerceptBackground
import com.example.percept.ui.components.PerceptCard
import com.example.percept.ui.components.PerceptGradientButton
import com.example.percept.ui.components.PerceptOutlineButton
import com.example.percept.ui.components.PerceptStatusPill
import com.example.percept.ui.components.PerceptTopBar
import com.example.percept.ui.theme.BorderAccent
import com.example.percept.ui.theme.BorderSubtle
import com.example.percept.ui.theme.CyanPrimary
import com.example.percept.ui.theme.CyanPurpleGradient
import com.example.percept.ui.theme.CyanSurface
import com.example.percept.ui.theme.PerceptTheme
import com.example.percept.ui.theme.PurplePrimary
import com.example.percept.ui.theme.PurpleSurface
import com.example.percept.ui.theme.SuccessGreen
import com.example.percept.ui.theme.SuccessSurface
import com.example.percept.ui.theme.SurfaceCardAlt
import com.example.percept.ui.theme.TextMuted
import com.example.percept.ui.theme.TextPrimary
import com.example.percept.ui.theme.TextSecondary
import com.example.percept.ui.theme.WarningAmber
import com.example.percept.viewmodel.DashboardUiState
import com.example.percept.viewmodel.DashboardViewModel

@Composable
fun DashboardScreen(
    dashboardViewModel: DashboardViewModel,
    onOpenSettings: () -> Unit,
    onOpenTests: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenModule: (ModuleType) -> Unit
) {
    val state by dashboardViewModel.uiState.collectAsStateWithLifecycle()
    DashboardScreenContent(
        state = state,
        onOpenSettings = onOpenSettings,
        onOpenTests = onOpenTests,
        onOpenHistory = onOpenHistory,
        onOpenAnalytics = onOpenAnalytics,
        onOpenModule = onOpenModule
    )
}

@Composable
private fun DashboardScreenContent(
    state: DashboardUiState,
    onOpenSettings: () -> Unit,
    onOpenTests: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenModule: (ModuleType) -> Unit
) {
    val profile = state.profile

    Column(modifier = Modifier.fillMaxSize()) {
        PerceptTopBar(
            title = "Dashboard",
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
                            text = "Welcome back, ${profile.firstName}!",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Ready for your daily cognitive workout?",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                    IconButton(
                        onClick = onOpenTests,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(CyanSurface)
                            .border(1.dp, CyanPrimary.copy(alpha = 0.45f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Quick Start",
                            tint = CyanPrimary
                        )
                    }
                }
            }

            item {
                PerceptCard(
                    containerColor = SurfaceCardAlt,
                    borderColor = BorderAccent
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PurpleSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = WarningAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Daily Focus Streak",
                                    style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                                )
                                Text(
                                    text = "\"Consistency sharpens perception.\"",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontStyle = FontStyle.Italic,
                                        color = TextMuted
                                    )
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            PerceptStatusPill(
                                text = "${profile.dayStreak} ${if (profile.dayStreak == 1) "DAY" else "DAYS"}",
                                textColor = CyanPrimary,
                                containerColor = CyanSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (profile.experimentsCompleted > 0) {
                                    "Synapse Index: ${profile.synapseMtr}"
                                } else {
                                    "Complete a test to begin"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (profile.experimentsCompleted > 0) SuccessGreen else TextMuted,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            item {
                PerceptCard(
                    borderColor = PurplePrimary.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PerceptStatusPill(
                            text = "FEATURED PROTOCOL",
                            textColor = PurplePrimary,
                            containerColor = PurpleSurface,
                            borderColor = PurplePrimary.copy(alpha = 0.4f)
                        )
                        Text(
                            text = state.featuredProtocol.stageLabel,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = state.featuredProtocol.title,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = state.featuredProtocol.description,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.featuredProtocol.targetLabel,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                        )
                        Text(
                            text = state.featuredProtocol.tierLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = CyanPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    PerceptGradientButton(
                        text = "Continue Workout",
                        brush = CyanPurpleGradient,
                        textColor = TextPrimary,
                        leadingIcon = Icons.Rounded.PlayArrow,
                        height = 46.dp,
                        onClick = onOpenTests
                    )
                }
            }

            item {
                SectionHeaderRow(
                    leftTitle = "BASELINE TELEMETRY",
                    rightLabel = "Saved locally",
                    rightColor = CyanPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TelemetryStatTile(
                            modifier = Modifier.weight(1f),
                            value = profile.experimentsCompleted.toString(),
                            label = "Completed",
                            badgeText = "TOTAL",
                            icon = Icons.Rounded.CheckCircleOutline,
                            accentColor = CyanPrimary
                        )
                        TelemetryStatTile(
                            modifier = Modifier.weight(1f),
                            value = if (profile.experimentsCompleted > 0) "${profile.averageScore} pts" else "—",
                            label = "Average Score",
                            badgeText = if (profile.experimentsCompleted > 0) "AVG" else "NEW",
                            icon = Icons.Rounded.AutoGraph,
                            accentColor = SuccessGreen
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TelemetryStatTile(
                            modifier = Modifier.weight(1f),
                            value = "${profile.overallAccuracy}%",
                            label = "Overall Accuracy",
                            badgeText = "ACC",
                            icon = Icons.Rounded.CenterFocusStrong,
                            accentColor = PurplePrimary
                        )
                        TelemetryStatTile(
                            modifier = Modifier.weight(1f),
                            value = if (profile.bestLatencyMs > 0) "${profile.bestLatencyMs} ms" else "—",
                            label = "Best Latency",
                            badgeText = "PEAK",
                            icon = Icons.Rounded.Speed,
                            accentColor = WarningAmber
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
                    Text(
                        text = "Cognitive Modules",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Explore All ›",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CyanPrimary,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenTests)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                val modules = state.modules
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        modules.getOrNull(0)?.let { module ->
                            ModuleTile(
                                module = module,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenModule(module.type) }
                            )
                        }
                        modules.getOrNull(1)?.let { module ->
                            ModuleTile(
                                module = module,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenModule(module.type) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        modules.getOrNull(2)?.let { module ->
                            ModuleTile(
                                module = module,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenModule(module.type) }
                            )
                        }
                        modules.getOrNull(3)?.let { module ->
                            ModuleTile(
                                module = module,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenModule(module.type) }
                            )
                        }
                    }
                }
            }

            item {
                SectionHeaderRow(
                    leftTitle = "Recent Sessions",
                    rightLabel = "LATEST 5",
                    rightColor = TextMuted
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (state.recentSessions.isEmpty()) {
                    PerceptCard {
                        Text(
                            text = "No recent telemetry sessions recorded yet.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap Tests below to start calibrating your baseline.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.recentSessions.forEach { session ->
                            SessionItemCard(session = session, onClick = onOpenHistory)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                PerceptOutlineButton(
                    text = "View Performance Analytics",
                    leadingIcon = Icons.Rounded.AutoGraph,
                    onClick = onOpenAnalytics,
                    contentColor = PurplePrimary
                )

                Spacer(modifier = Modifier.height(10.dp))

                PerceptOutlineButton(
                    text = "View Full Telemetry History",
                    leadingIcon = Icons.Rounded.History,
                    onClick = onOpenHistory,
                    contentColor = CyanPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    leftTitle: String,
    rightLabel: String,
    rightColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = leftTitle,
            style = MaterialTheme.typography.labelMedium.copy(
                color = TextSecondary,
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = rightLabel,
            style = MaterialTheme.typography.labelSmall.copy(
                color = rightColor,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
private fun TelemetryStatTile(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    badgeText: String,
    icon: ImageVector,
    accentColor: Color
) {
    PerceptCard(
        modifier = modifier,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
        )
    }
}

@Composable
private fun ModuleTile(
    module: CognitiveModuleSummary,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val (icon, tint) = when (module.type) {
        ModuleType.REACTION -> Icons.Rounded.Bolt to CyanPrimary
        ModuleType.MEMORY -> Icons.Rounded.GridView to PurplePrimary
        ModuleType.FOCUS -> Icons.Rounded.CenterFocusStrong to SuccessGreen
        ModuleType.PATTERN -> Icons.Rounded.Psychology to WarningAmber
    }

    PerceptCard(
        modifier = modifier,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
            PerceptStatusPill(
                text = module.badgeValue,
                textColor = tint,
                containerColor = tint.copy(alpha = 0.12f),
                borderColor = tint.copy(alpha = 0.35f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = module.title,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = module.subtitle,
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextMuted,
                letterSpacing = 0.2.sp
            )
        )
    }
}

@Composable
private fun SessionItemCard(
    session: SessionRecord,
    onClick: () -> Unit
) {
    val icon = when (session.moduleType) {
        ModuleType.REACTION -> Icons.Rounded.Bolt
        ModuleType.MEMORY -> Icons.Rounded.GridView
        ModuleType.FOCUS -> Icons.Rounded.CenterFocusStrong
        ModuleType.PATTERN -> Icons.Rounded.Psychology
    }

    PerceptCard(
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CyanSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = CyanPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = session.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (session.tag != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            PerceptStatusPill(
                                text = session.tag,
                                textColor = SuccessGreen,
                                containerColor = SuccessSurface,
                                borderColor = SuccessGreen.copy(alpha = 0.4f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = session.timestampLabel,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = session.primaryResult,
                    style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                )
                Text(
                    text = session.secondaryResult,
                    style = MaterialTheme.typography.bodySmall.copy(color = CyanPrimary)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardScreenPreview() {
    val sampleState = DashboardUiState(
        profile = UserProfile(),
        featuredProtocol = FeaturedProtocol(),
        modules = listOf(
            CognitiveModuleSummary(ModuleType.REACTION, "Reaction Test", "Speed • Visual stimuli", "218 ms"),
            CognitiveModuleSummary(ModuleType.MEMORY, "Memory Grid", "Memory • Spatial span", "Level 8"),
            CognitiveModuleSummary(ModuleType.FOCUS, "Focus Finder", "Attention • Selective", "96%"),
            CognitiveModuleSummary(ModuleType.PATTERN, "Pattern Flow", "Logic • Inductive", "890 pts")
        ),
        recentSessions = listOf(
            SessionRecord("sess-01", ModuleType.REACTION, "Reaction Test", "Today, 10:14 AM", "920 pts", "224 ms", "Fast!"),
            SessionRecord("sess-02", ModuleType.FOCUS, "Focus Finder", "Yesterday, 4:45 PM", "96% Acc", "45s duration")
        )
    )
    PerceptTheme {
        PerceptBackground {
            DashboardScreenContent(
                state = sampleState,
                onOpenSettings = {},
                onOpenTests = {},
                onOpenHistory = {},
                onOpenAnalytics = {},
                onOpenModule = {}
            )
        }
    }
}
