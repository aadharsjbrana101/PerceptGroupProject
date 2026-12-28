package com.example.percept.ui.screens.settings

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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.percept.model.DisplayThemeMode
import com.example.percept.model.UserSettings
import com.example.percept.ui.components.PerceptBackground
import com.example.percept.ui.components.PerceptCard
import com.example.percept.ui.components.PerceptStatusPill
import com.example.percept.ui.components.PerceptTopBar
import com.example.percept.ui.theme.BorderSubtle
import com.example.percept.ui.theme.CyanPrimary
import com.example.percept.ui.theme.CyanSurface
import com.example.percept.ui.theme.ErrorBorder
import com.example.percept.ui.theme.ErrorRed
import com.example.percept.ui.theme.ErrorSurface
import com.example.percept.ui.theme.NavyDeep
import com.example.percept.ui.theme.PerceptTheme
import com.example.percept.ui.theme.SurfaceCard
import com.example.percept.ui.theme.SurfaceCardAlt
import com.example.percept.ui.theme.TextMuted
import com.example.percept.ui.theme.TextPrimary
import com.example.percept.ui.theme.TextSecondary
import com.example.percept.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    onNavigateBack: () -> Unit
) {
    val settings by settingsViewModel.userSettings.collectAsStateWithLifecycle()

    SettingsScreenContent(
        settings = settings,
        onSetSoundAndHaptics = settingsViewModel::setSoundAndHaptics,
        onSetSessionReminders = settingsViewModel::setSessionReminders,
        onSetAutoSyncTelemetry = settingsViewModel::setAutoSyncTelemetry,
        onSetDisplayMode = settingsViewModel::setDisplayMode,
        onResetSessionData = settingsViewModel::resetSessionData,
        onNavigateBack = onNavigateBack
    )
}

@Composable
private fun SettingsScreenContent(
    settings: UserSettings,
    onSetSoundAndHaptics: (Boolean) -> Unit,
    onSetSessionReminders: (Boolean) -> Unit,
    onSetAutoSyncTelemetry: (Boolean) -> Unit,
    onSetDisplayMode: (DisplayThemeMode) -> Unit,
    onResetSessionData: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = SurfaceCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Reset Session Data?") },
            text = {
                Text("This clears your local experiment counters, streak, and recent sessions.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetSessionData()
                        showResetDialog = false
                    }
                ) {
                    Text("Reset", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = CyanPrimary)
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
                title = "Settings",
                subtitle = "SYSTEM CONFIGURATION",
                showBackButton = true,
                onBackClick = onNavigateBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "EXPERIMENT & TELEMETRY PREFERENCES",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = CyanPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    PerceptCard(contentPadding = PaddingValues(0.dp)) {
                        SettingSwitchItem(
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            title = "Sound & Haptic Feedback",
                            subtitle = "Ultra-low latency audio click & vibration",
                            checked = settings.soundAndHapticFeedback,
                            onCheckedChange = onSetSoundAndHaptics
                        )
                        HorizontalDivider(color = BorderSubtle)
                        SettingSwitchItem(
                            icon = Icons.Rounded.NotificationsActive,
                            title = "Session Reminders",
                            subtitle = "Daily circadian stimulus testing queue",
                            checked = settings.sessionReminders,
                            onCheckedChange = onSetSessionReminders
                        )
                        HorizontalDivider(color = BorderSubtle)
                        SettingSwitchItem(
                            icon = Icons.Rounded.CloudSync,
                            title = "Auto-Sync Telemetry",
                            subtitle = "Queue session data for Firebase sync",
                            checked = settings.autoSyncTelemetry,
                            onCheckedChange = onSetAutoSyncTelemetry
                        )
                    }
                }

                item {
                    Text(
                        text = "DISPLAY & DARK MODE",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = CyanPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    PerceptCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.DarkMode,
                                contentDescription = null,
                                tint = CyanPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Select Display Calibration",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            DisplayThemeMode.entries.forEach { mode ->
                                val selected = settings.displayMode == mode
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) CyanSurface else SurfaceCardAlt)
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) CyanPrimary else BorderSubtle,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { onSetDisplayMode(mode) }
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = if (selected) CyanPrimary else TextPrimary
                                            )
                                        )
                                        Text(
                                            text = mode.subtitle,
                                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = CyanPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "ARCHITECTURE & DATA",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = CyanPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    PerceptCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Psychology,
                                    contentDescription = null,
                                    tint = CyanPrimary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Percept Engine", style = MaterialTheme.typography.titleMedium)
                            }
                            PerceptStatusPill(text = "v1.0.4 • Group 4")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Firebase project percept-4530a ready for google-services.json integration.",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    PerceptCard(
                        containerColor = ErrorSurface.copy(alpha = 0.55f),
                        borderColor = ErrorBorder,
                        onClick = { showResetDialog = true }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteForever,
                                contentDescription = null,
                                tint = ErrorRed
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Reset Session Data",
                                    style = MaterialTheme.typography.titleMedium.copy(color = ErrorRed)
                                )
                                Text(
                                    text = "Clear local experiment trials and recalibrate baseline",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(CyanSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CyanPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = NavyDeep,
                checkedTrackColor = CyanPrimary,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = SurfaceCardAlt
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    PerceptTheme {
        SettingsScreenContent(
            settings = UserSettings(),
            onSetSoundAndHaptics = {},
            onSetSessionReminders = {},
            onSetAutoSyncTelemetry = {},
            onSetDisplayMode = {},
            onResetSessionData = {},
            onNavigateBack = {}
        )
    }
}
