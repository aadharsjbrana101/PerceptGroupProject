package com.example.percept.navigation

import com.example.percept.model.ExperimentDifficulty
import com.example.percept.model.ModuleType

sealed class PerceptRoute(val route: String) {
    data object Splash : PerceptRoute("splash")
    data object Login : PerceptRoute("login")
    data object Register : PerceptRoute("register")
    data object ForgotPassword : PerceptRoute("forgot_password")
    data object Home : PerceptRoute("home")
    data object Tests : PerceptRoute("tests")
    data object History : PerceptRoute("history")
    data object Profile : PerceptRoute("profile")
    data object EditProfile : PerceptRoute("edit_profile")
    data object Settings : PerceptRoute("settings")
    data object Results : PerceptRoute("results")
    data object Analytics : PerceptRoute("analytics")

    data object ReactionGame : PerceptRoute("reaction/{difficulty}") {
        fun create(difficulty: ExperimentDifficulty): String = "reaction/${difficulty.name}"
    }

    data object MemoryGame : PerceptRoute("memory/{difficulty}") {
        fun create(difficulty: ExperimentDifficulty): String = "memory/${difficulty.name}"
    }

    data object FocusGame : PerceptRoute("focus/{difficulty}") {
        fun create(difficulty: ExperimentDifficulty): String = "focus/${difficulty.name}"
    }

    data object PatternGame : PerceptRoute("pattern/{difficulty}") {
        fun create(difficulty: ExperimentDifficulty): String = "pattern/${difficulty.name}"
    }

    companion object {
        fun gameRouteFor(moduleType: ModuleType, difficulty: ExperimentDifficulty): String {
            return when (moduleType) {
                ModuleType.REACTION -> ReactionGame.create(difficulty)
                ModuleType.MEMORY -> MemoryGame.create(difficulty)
                ModuleType.FOCUS -> FocusGame.create(difficulty)
                ModuleType.PATTERN -> PatternGame.create(difficulty)
            }
        }
    }
}
