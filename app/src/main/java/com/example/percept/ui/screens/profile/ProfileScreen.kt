package com.example.percept.ui.screens.profile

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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.percept.model.UserProfile
import com.example.percept.model.UserSettings
import com.example.percept.ui.components.PerceptBackground
import com.example.percept.ui.components.PerceptCard
import com.example.percept.ui.components.PerceptOutlineButton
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
import com.example.percept.ui.theme.PurplePrimary
import com.example.percept.ui.theme.PurpleSurface
import com.example.percept.ui.theme.SurfaceCard
import com.example.percept.ui.theme.SurfaceCardAlt
import com.example.percept.ui.theme.TextMuted
import com.example.percept.ui.theme.TextPrimary
import com.example.percept.ui.theme.TextSecondary
import com.example.percept.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    onEditProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val profile by profileViewModel.userProfile.collectAsStateWithLifecycle()
    val settings by profileViewModel.userSettings.collectAsStateWithLifecycle()

    ProfileScreenContent(
        profile = profile,
        settings = settings,
        onEditProfile = onEditProfile,
        onOpenSettings = onOpenSettings,
        onToggleSoundAndHaptics = profileViewModel::toggleSoundAndHaptics,
        onToggleSessionReminders = profileViewModel::toggleSessionReminders,
        onResetSessionData = profileViewModel::resetSessionData,
        onLogout = { profileViewModel.logout(onLoggedOut) }
    )
}

@Composable
private fun ProfileScreenContent(
    profile: UserProfile,
    settings: UserSettings,
    onEditProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleSoundAndHaptics: (Boolean) -> Unit,
    onToggleSessionReminders: (Boolean) -> Unit,
    onResetSessionData: () -> Unit,
    onLogout: () -> Unit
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
                Text("This clears your local experiment counters, streak, and telemetry logs. This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetSessionData()
                        showResetDialog = false
                    }
                ) {
                    Text("Reset Data", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = CyanPrimary)
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PerceptTopBar(
            title = "Student Profile",
            subtitle = "PERCEPT",
            onActionClick = onOpenSettings
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                PerceptCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SurfaceCardAlt
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(CyanPrimary, PurplePrimary))
                                )
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(NavyDeep),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.initials,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = CyanPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = profile.fullName,
                                style = MaterialTheme.typography.titleLarge
                            )
                            if (profile.isVerified) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Verified Student",
                                    tint = CyanPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = profile.email,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        PerceptStatusPill(
                            text = profile.cohort,
                            textColor = CyanPrimary,
                            containerColor = CyanSurface
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = BorderSubtle)
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ProfileStatColumn(
                                icon = Icons.Rounded.Science,
                                value = profile.totalProfileExperiments.toString(),
                                label = "Experiments"
                            )
                            ProfileStatColumn(
                                icon = Icons.Rounded.LocalFireDepartment,
                                value = profile.dayStreak.toString(),
                                label = "Day Streak"
                            )
                            ProfileStatColumn(
                                icon = Icons.Rounded.Bolt,
                                value = profile.synapseMtr.toString(),
                                label = "Synapse MTR"
                            )
                        }
                    }
                }
            }

            item {
                SectionLabelRow(left = "APP SETTINGS", right = "System v1.4")
                Spacer(modifier = Modifier.height(8.dp))

                PerceptCard(contentPadding = PaddingValues(0.dp)) {
                    SettingsNavigationRow(
                        icon = Icons.Rounded.Edit,
                        title = "Edit Profile",
                        subtitle = "Update personal cohort & research tag",
                        onClick = onEditProfile
                    )
                    HorizontalDivider(color = BorderSubtle)
                    SettingsToggleRow(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        title = "Sound & Haptic Feedback",
                        subtitle = "Ultra-low latency audio click & vibration",
                        checked = settings.soundAndHapticFeedback,
                        onCheckedChange = onToggleSoundAndHaptics
                    )
                    HorizontalDivider(color = BorderSubtle)
                    SettingsToggleRow(
                        icon = Icons.Rounded.NotificationsActive,
                        title = "Session Reminders",
                        subtitle = "Daily circadian stimulus testing queue",
                        checked = settings.sessionReminders,
                        onCheckedChange = onToggleSessionReminders
                    )
                    HorizontalDivider(color = BorderSubtle)
                    SettingsNavigationRow(
                        icon = Icons.Rounded.DarkMode,
                        title = "Display & Dark Mode",
                        subtitle = settings.displayMode.subtitle,
                        trailingBadge = settings.displayMode.label,
                        onClick = onOpenSettings
                    )
                }
            }

            item {
                SectionLabelRow(left = "ABOUT & PROJECT ARCHITECTURE", right = "")
                Spacer(modifier = Modifier.height(8.dp))

                PerceptCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = CyanPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("About Percept", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "Build 2026.06",
                            style = MaterialTheme.typography.labelSmall.copy(color = CyanPrimary)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Kotlin & Jetpack Compose Final Project by Group 4",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PerceptStatusPill(
                            text = "Jetpack Compose",
                            textColor = CyanPrimary,
                            containerColor = CyanSurface
                        )
                        PerceptStatusPill(
                            text = "Coroutines",
                            textColor = PurplePrimary,
                            containerColor = PurpleSurface,
                            borderColor = PurplePrimary.copy(alpha = 0.4f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = BorderSubtle)
                    Spacer(modifier = Modifier.height(12.dp))

                    InfoBlock(
                        icon = Icons.Rounded.Psychology,
                        title = "Scientific Methodology & Disclaimer",
                        body = "Educational cognitive exercise tool, not a medical diagnostic app. Reaction latencies reflect device input poll rate boundaries."
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderSubtle)
                    Spacer(modifier = Modifier.height(12.dp))

                    InfoBlock(
                        icon = Icons.Rounded.Storage,
                        title = "Data & Local Storage",
                        body = "Session telemetry is stored locally and prepared for Firebase Auth & Cloud Firestore synchronization."
                    )
                }
            }

            item {
                SectionLabelRow(left = "ACCOUNT & SAFETY", right = "")
                Spacer(modifier = Modifier.height(8.dp))

                PerceptCard(
                    containerColor = ErrorSurface.copy(alpha = 0.55f),
                    borderColor = ErrorBorder,
                    onClick = { showResetDialog = true }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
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
                                    text = "Purge local stimulus trials and recalibrate baseline",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                PerceptOutlineButton(
                    text = "Log Out",
                    leadingIcon = Icons.AutoMirrored.Rounded.Logout,
                    borderColor = BorderSubtle,
                    contentColor = TextPrimary,
                    onClick = onLogout
                )

                Spacer(modifier = Modifier.height(18.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "<> DEVELOPED WITH KOTLIN & JETPACK COMPOSE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Cognitive Neuroscience Laboratory • Group 4",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )
                    Text(
                        text = "• Academic License 2026",
                        style = MaterialTheme.typography.labelSmall.copy(color = CyanPrimary)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ProfileStatColumn(
    icon: ImageVector,
    value: String,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CyanPrimary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextSecondary,
                letterSpacing = 0.3.sp
            )
        )
    }
}

@Composable
private fun SectionLabelRow(left: String, right: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = left,
            style = MaterialTheme.typography.labelMedium.copy(
                color = CyanPrimary,
                fontWeight = FontWeight.Bold
            )
        )
        if (right.isNotEmpty()) {
            Text(
                text = right,
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
            )
        }
    }
}

@Composable
private fun SettingsNavigationRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingBadge: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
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
        if (trailingBadge != null) {
            PerceptStatusPill(text = trailingBadge)
            Spacer(modifier = Modifier.width(6.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = TextMuted
        )
    }
}

@Composable
private fun SettingsToggleRow(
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

@Composable
private fun InfoBlock(
    icon: ImageVector,
    title: String,
    body: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = body, style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    PerceptTheme {
        PerceptBackground {
            ProfileScreenContent(
                profile = UserProfile(),
                settings = UserSettings(),
                onEditProfile = {},
                onOpenSettings = {},
                onToggleSoundAndHaptics = {},
                onToggleSessionReminders = {},
                onResetSessionData = {},
                onLogout = {}
            )
        }
    }
}
