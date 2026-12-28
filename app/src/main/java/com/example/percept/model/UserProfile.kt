package com.example.percept.model

data class UserProfile(
    val uid: String = "",
    val fullName: String = "Alex Chen",
    val email: String = "alex.chen@student.university.edu",
    val cohort: String = "Undergraduate Computing • Class of 2026",
    val researchTag: String = "Cognitive Neuroscience Lab",
    val isVerified: Boolean = true,
    val experimentsCompleted: Int = 28,
    val totalProfileExperiments: Int = 34,
    val dayStreak: Int = 5,
    val synapseMtr: Int = 882,
    val averageScore: Int = 842,
    val overallAccuracy: Double = 94.2,
    val bestLatencyMs: Int = 218
) {
    val firstName: String
        get() = fullName.trim().substringBefore(" ").ifBlank { "Student" }

    val initials: String
        get() = fullName.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "PC" }
}
