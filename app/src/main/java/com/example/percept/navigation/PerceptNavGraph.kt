package com.example.percept.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.percept.model.ExperimentDifficulty
import com.example.percept.ui.components.BottomNavTab
import com.example.percept.ui.components.PerceptBackground
import com.example.percept.ui.components.PerceptBottomBar
import com.example.percept.ui.screens.analytics.PerformanceDashboardScreen
import com.example.percept.ui.screens.auth.ForgotPasswordScreen
import com.example.percept.ui.screens.auth.LoginScreen
import com.example.percept.ui.screens.auth.RegisterScreen
import com.example.percept.ui.screens.dashboard.DashboardScreen
import com.example.percept.ui.screens.experiments.ExperimentHubScreen
import com.example.percept.ui.screens.experiments.FocusFinderScreen
import com.example.percept.ui.screens.experiments.MemoryChallengeScreen
import com.example.percept.ui.screens.experiments.PatternRecognitionScreen
import com.example.percept.ui.screens.experiments.ReactionTestScreen
import com.example.percept.ui.screens.history.ExperimentHistoryScreen
import com.example.percept.ui.screens.profile.EditProfileScreen
import com.example.percept.ui.screens.profile.ProfileScreen
import com.example.percept.ui.screens.results.ExperimentResultsScreen
import com.example.percept.ui.screens.settings.SettingsScreen
import com.example.percept.ui.screens.splash.SplashScreen
import com.example.percept.ui.theme.PerceptTheme
import com.example.percept.viewmodel.AuthViewModel
import com.example.percept.viewmodel.DashboardViewModel
import com.example.percept.viewmodel.ExperimentHubViewModel
import com.example.percept.viewmodel.ProfileViewModel
import com.example.percept.viewmodel.SettingsViewModel

@Composable
fun PerceptNavGraph(
    authViewModel: AuthViewModel = viewModel(),
    dashboardViewModel: DashboardViewModel = viewModel(),
    experimentHubViewModel: ExperimentHubViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val settings by settingsViewModel.userSettings.collectAsStateWithLifecycle()

    val currentBottomTab = BottomNavTab.entries.firstOrNull { it.route == currentRoute }

    val navigateToBottomTab: (BottomNavTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navigateToResultsFromGame: (String) -> Unit = { gameRoutePattern ->
        navController.navigate(PerceptRoute.Results.route) {
            popUpTo(gameRoutePattern) { inclusive = true }
        }
    }

    PerceptTheme(displayMode = settings.displayMode) {
    PerceptBackground {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                if (currentBottomTab != null) {
                    PerceptBottomBar(
                        selectedTab = currentBottomTab,
                        onTabSelected = navigateToBottomTab
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                NavHost(
                    navController = navController,
                    startDestination = PerceptRoute.Splash.route
                ) {
                    composable(PerceptRoute.Splash.route) {
                        SplashScreen(
                            isSignedIn = currentUser != null,
                            onContinueToApp = { signedIn ->
                                val target = if (signedIn) {
                                    PerceptRoute.Home.route
                                } else {
                                    PerceptRoute.Login.route
                                }
                                navController.navigate(target) {
                                    popUpTo(PerceptRoute.Splash.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(PerceptRoute.Login.route) {
                        LoginScreen(
                            authViewModel = authViewModel,
                            onLoginSuccess = {
                                navController.navigate(PerceptRoute.Home.route) {
                                    popUpTo(PerceptRoute.Login.route) { inclusive = true }
                                }
                            },
                            onQuickStartGuest = {
                                navController.navigate(PerceptRoute.Home.route) {
                                    popUpTo(PerceptRoute.Login.route) { inclusive = true }
                                }
                            },
                            onNavigateToRegister = {
                                navController.navigate(PerceptRoute.Register.route)
                            },
                            onNavigateToForgotPassword = {
                                navController.navigate(PerceptRoute.ForgotPassword.route)
                            }
                        )
                    }

                    composable(PerceptRoute.Register.route) {
                        RegisterScreen(
                            authViewModel = authViewModel,
                            onRegisterSuccess = {
                                navController.navigate(PerceptRoute.Home.route) {
                                    popUpTo(PerceptRoute.Login.route) { inclusive = true }
                                }
                            },
                            onBackToLogin = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(PerceptRoute.ForgotPassword.route) {
                        ForgotPasswordScreen(
                            authViewModel = authViewModel,
                            onBackToLogin = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(PerceptRoute.Home.route) {
                        DashboardScreen(
                            dashboardViewModel = dashboardViewModel,
                            onOpenSettings = {
                                navController.navigate(PerceptRoute.Settings.route)
                            },
                            onOpenTests = {
                                navigateToBottomTab(BottomNavTab.TESTS)
                            },
                            onOpenHistory = {
                                navigateToBottomTab(BottomNavTab.HISTORY)
                            },
                            onOpenAnalytics = {
                                navController.navigate(PerceptRoute.Analytics.route)
                            },
                            onOpenModule = { moduleType ->
                                navController.navigate(
                                    PerceptRoute.gameRouteFor(moduleType, ExperimentDifficulty.STANDARD)
                                )
                            }
                        )
                    }

                    composable(PerceptRoute.Tests.route) {
                        ExperimentHubScreen(
                            hubViewModel = experimentHubViewModel,
                            onOpenSettings = {
                                navController.navigate(PerceptRoute.Settings.route)
                            },
                            onStartExperiment = { moduleType, difficulty ->
                                navController.navigate(
                                    PerceptRoute.gameRouteFor(moduleType, difficulty)
                                )
                            }
                        )
                    }

                    composable(
                        route = PerceptRoute.ReactionGame.route,
                        arguments = listOf(navArgument("difficulty") { type = NavType.StringType })
                    ) { entry ->
                        val diff = parseDifficulty(entry.arguments?.getString("difficulty"))
                        ReactionTestScreen(
                            difficulty = diff,
                            hapticsEnabled = settings.soundAndHapticFeedback,
                            onCompleted = { navigateToResultsFromGame(PerceptRoute.ReactionGame.route) },
                            onExit = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = PerceptRoute.MemoryGame.route,
                        arguments = listOf(navArgument("difficulty") { type = NavType.StringType })
                    ) { entry ->
                        val diff = parseDifficulty(entry.arguments?.getString("difficulty"))
                        MemoryChallengeScreen(
                            difficulty = diff,
                            hapticsEnabled = settings.soundAndHapticFeedback,
                            onCompleted = { navigateToResultsFromGame(PerceptRoute.MemoryGame.route) },
                            onExit = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = PerceptRoute.FocusGame.route,
                        arguments = listOf(navArgument("difficulty") { type = NavType.StringType })
                    ) { entry ->
                        val diff = parseDifficulty(entry.arguments?.getString("difficulty"))
                        FocusFinderScreen(
                            difficulty = diff,
                            hapticsEnabled = settings.soundAndHapticFeedback,
                            onCompleted = { navigateToResultsFromGame(PerceptRoute.FocusGame.route) },
                            onExit = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = PerceptRoute.PatternGame.route,
                        arguments = listOf(navArgument("difficulty") { type = NavType.StringType })
                    ) { entry ->
                        val diff = parseDifficulty(entry.arguments?.getString("difficulty"))
                        PatternRecognitionScreen(
                            difficulty = diff,
                            hapticsEnabled = settings.soundAndHapticFeedback,
                            onCompleted = { navigateToResultsFromGame(PerceptRoute.PatternGame.route) },
                            onExit = { navController.popBackStack() }
                        )
                    }

                    composable(PerceptRoute.Results.route) {
                        ExperimentResultsScreen(
                            onPlayAgain = { moduleType, difficulty ->
                                navController.navigate(PerceptRoute.gameRouteFor(moduleType, difficulty)) {
                                    popUpTo(PerceptRoute.Results.route) { inclusive = true }
                                }
                            },
                            onOpenPerformanceDashboard = {
                                navController.navigate(PerceptRoute.Analytics.route)
                            },
                            onBackToHub = {
                                navController.popBackStack()
                                navigateToBottomTab(BottomNavTab.TESTS)
                            },
                            onBackToHome = {
                                navController.popBackStack()
                                navigateToBottomTab(BottomNavTab.HOME)
                            }
                        )
                    }

                    composable(PerceptRoute.Analytics.route) {
                        PerformanceDashboardScreen(
                            onNavigateBack = { navController.popBackStack() },
                            onStartPrescribedSession = { moduleType ->
                                navController.navigate(
                                    PerceptRoute.gameRouteFor(moduleType, ExperimentDifficulty.STANDARD)
                                )
                            }
                        )
                    }

                    composable(PerceptRoute.History.route) {
                        ExperimentHistoryScreen(
                            onOpenSettings = {
                                navController.navigate(PerceptRoute.Settings.route)
                            },
                            onOpenAnalytics = {
                                navController.navigate(PerceptRoute.Analytics.route)
                            },
                            onOpenResultDetail = {
                                navController.navigate(PerceptRoute.Results.route)
                            },
                            onStartExperiments = {
                                navigateToBottomTab(BottomNavTab.TESTS)
                            }
                        )
                    }

                    composable(PerceptRoute.Profile.route) {
                        ProfileScreen(
                            profileViewModel = profileViewModel,
                            onEditProfile = {
                                navController.navigate(PerceptRoute.EditProfile.route)
                            },
                            onOpenSettings = {
                                navController.navigate(PerceptRoute.Settings.route)
                            },
                            onLoggedOut = {
                                navController.navigate(PerceptRoute.Login.route) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(PerceptRoute.EditProfile.route) {
                        EditProfileScreen(
                            profileViewModel = profileViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable(PerceptRoute.Settings.route) {
                        SettingsScreen(
                            settingsViewModel = settingsViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
    }
}

private fun parseDifficulty(raw: String?): ExperimentDifficulty {
    return ExperimentDifficulty.entries.firstOrNull { it.name == raw }
        ?: ExperimentDifficulty.STANDARD
}
