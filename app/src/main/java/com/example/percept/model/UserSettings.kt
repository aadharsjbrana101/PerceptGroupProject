package com.example.percept.model

enum class DisplayThemeMode(val label: String, val subtitle: String) {
    OLED_DARK("OLED Dark (System)", "Calibrated for OLEDs"),
    DEEP_NAVY("Deep Navy Lab", "Low-glare telemetry palette"),
    HIGH_CONTRAST("High Contrast", "Elevated stimulus contrast")
}

data class UserSettings(
    val soundAndHapticFeedback: Boolean = true,
    val sessionReminders: Boolean = true,
    val displayMode: DisplayThemeMode = DisplayThemeMode.OLED_DARK,
    val autoSyncTelemetry: Boolean = true
)
