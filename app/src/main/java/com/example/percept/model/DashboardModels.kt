package com.example.percept.model

enum class ModuleType {
    REACTION,
    MEMORY,
    FOCUS,
    PATTERN
}

data class CognitiveModuleSummary(
    val type: ModuleType,
    val title: String,
    val subtitle: String,
    val badgeValue: String
)

data class SessionRecord(
    val id: String,
    val moduleType: ModuleType,
    val title: String,
    val timestampLabel: String,
    val primaryResult: String,
    val secondaryResult: String,
    val tag: String? = null
)

data class FeaturedProtocol(
    val title: String = "Memory Matrix Challenge",
    val stageLabel: String = "Stage 3 of 12",
    val description: String = "Spatial recall trial. Target 9 cells within 1.2s intervals to elevate your neuro-agility index.",
    val targetLabel: String = "COGNITIVE LOAD TARGET",
    val tierLabel: String = "Tier 4 (High)"
)
