package com.example.percept.model

enum class ExperimentCategory(val label: String) {
    SPEED("Speed"),
    MEMORY("Memory"),
    ATTENTION("Attention"),
    LOGIC("Logic")
}

enum class ExperimentDifficulty(
    val label: String,
    val badge: String
) {
    EASY("Easy", "Tier 1"),
    STANDARD("Standard", "Tier 2"),
    HARD("Hard", "Tier 3")
}

enum class AnalyticsTimeRange(val label: String) {
    LAST_7_DAYS("Last 7 Days"),
    DAYS_30("30 Days"),
    ALL_TIME("All Time")
}

data class ExperimentDescriptor(
    val moduleType: ModuleType,
    val title: String,
    val categoryTag: String,
    val category: ExperimentCategory,
    val shortDescription: String,
    val estimatedDuration: String,
    val specLabel: String,
    val instructions: List<String>,
    val scoreExplanation: String,
    val ctaLabel: String
)

data class TrialBreakdownItem(
    val label: String,
    val valueLabel: String,
    val fraction: Float,
    val isBest: Boolean = false,
    val isValid: Boolean = true
)

data class ExperimentResult(
    val id: String,
    val moduleType: ModuleType,
    val difficulty: ExperimentDifficulty,
    val timestampMillis: Long,
    val score: Int,
    val accuracyPercent: Double,
    val durationSeconds: Double,
    val avgLatencyMs: Int? = null,
    val fastestLatencyMs: Int? = null,
    val correctItems: Int? = null,
    val totalItems: Int? = null,
    val summaryMetricLabel: String,
    val efficacyBadge: String,
    val feedbackMessage: String,
    val scoreExplanation: String,
    val trialBreakdown: List<TrialBreakdownItem> = emptyList()
)

object ExperimentCatalog {
    val all: List<ExperimentDescriptor> = listOf(
        ExperimentDescriptor(
            moduleType = ModuleType.REACTION,
            title = "Reaction Test",
            categoryTag = "SPEED & REFLEX",
            category = ExperimentCategory.SPEED,
            shortDescription = "Measures how quickly you respond to an unexpected visual stimulus after a random delay.",
            estimatedDuration = "~30 sec • 5 trials",
            specLabel = "Stimulus Delay: 1.4s - 3.8s",
            instructions = listOf(
                "Wait calmly while the scanner field calibrates.",
                "Do not tap early — premature taps count as a false start.",
                "As soon as the circle turns bright cyan and displays TAP NOW!, tap immediately.",
                "Complete 5 valid trials to calculate your fastest and average reaction time in milliseconds."
            ),
            scoreExplanation = "Score (0–1000) combines your average reaction speed in milliseconds and valid trial consistency.",
            ctaLabel = "Start Test"
        ),
        ExperimentDescriptor(
            moduleType = ModuleType.MEMORY,
            title = "Memory Challenge",
            categoryTag = "WORKING MEMORY",
            category = ExperimentCategory.MEMORY,
            shortDescription = "Observe the illuminated sequence of tiles and reproduce it in exact order once hidden.",
            estimatedDuration = "~45 sec • 3 rounds",
            specLabel = "Cognitive Span: 3x3 to 4x4",
            instructions = listOf(
                "Watch each illuminated tile carefully during the Observe phase.",
                "Once the sequence disappears, tap the tiles in the exact same order.",
                "Higher difficulty levels increase grid size and sequence length.",
                "Your score reflects exact recall accuracy and sequence length."
            ),
            scoreExplanation = "Score (0–1000) reflects the percentage of sequence tiles recalled in the correct order.",
            ctaLabel = "Start Challenge"
        ),
        ExperimentDescriptor(
            moduleType = ModuleType.FOCUS,
            title = "Focus Finder",
            categoryTag = "SELECTIVE ATTENTION",
            category = ExperimentCategory.ATTENTION,
            shortDescription = "Identify target geometric symbols amidst visual distractors before the round timer expires.",
            estimatedDuration = "~40 sec • 3 rounds",
            specLabel = "Distractor Density: Dynamic",
            instructions = listOf(
                "Read the target shape and color rule shown at the top before tapping.",
                "Tap every matching target symbol on the grid while ignoring distractors.",
                "Each distractor tap reduces your accuracy score.",
                "Find all targets across 3 randomized rounds before the countdown ends."
            ),
            scoreExplanation = "Score (0–1000) balances target hit rate, low false taps, and remaining round time.",
            ctaLabel = "Start Focus"
        ),
        ExperimentDescriptor(
            moduleType = ModuleType.PATTERN,
            title = "Pattern Recognition",
            categoryTag = "LOGICAL REASONING",
            category = ExperimentCategory.LOGIC,
            shortDescription = "Discover the governing rule in visual or symbolic sequences and select the missing element.",
            estimatedDuration = "~60 sec • 5 puzzles",
            specLabel = "Complexity: Adaptive Rules",
            instructions = listOf(
                "Inspect the sequence or matrix and identify the rule connecting each item.",
                "Select one of the four answer choices to fill the ? slot.",
                "Tap Submit Answer to receive immediate feedback before advancing.",
                "Complete all 5 randomized puzzles to measure inductive reasoning accuracy."
            ),
            scoreExplanation = "Score (0–1000) measures how many visual patterns you solved accurately across the session.",
            ctaLabel = "Start Patterns"
        )
    )

    fun byType(type: ModuleType): ExperimentDescriptor =
        all.first { it.moduleType == type }
}
