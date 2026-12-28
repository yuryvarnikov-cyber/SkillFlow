package com.example.skillflow

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.skillflow.model.WorkoutCatalog
import com.example.skillflow.ui.MainViewModel
import com.example.skillflow.ui.screens.HomeScreen
import com.example.skillflow.ui.screens.SettingsScreen
import com.example.skillflow.ui.screens.StatsScreen
import com.example.skillflow.ui.screens.WarmupScreen
import com.example.skillflow.ui.screens.WorkoutScreen

@Composable
fun SkillFlowApp(vm: MainViewModel = viewModel()) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                vm = vm,
                onStart = { code -> nav.navigate("warmup/${code}") },
                onResume = { code, startedAt -> nav.navigate("workout/${code}/${startedAt}") },
                onStats = { nav.navigate("stats") },
                onSettings = { nav.navigate("settings") }
            )
        }
        composable(
            route = "warmup/{code}",
            arguments = listOf(navArgument("code") { type = NavType.StringType })
        ) { backStack ->
            val code = backStack.arguments?.getString("code") ?: "A"
            val workout = WorkoutCatalog.byCode(code) ?: WorkoutCatalog.A
            WarmupScreen(
                workout = workout,
                onDone = { startedAt ->
                    nav.navigate("workout/${code}/${startedAt}") {
                        popUpTo("warmup/${code}") { inclusive = true }
                    }
                },
                onBack = { nav.popBackStack() }
            )
        }
        composable(
            route = "workout/{code}/{startedAt}",
            arguments = listOf(
                navArgument("code") { type = NavType.StringType },
                navArgument("startedAt") { type = NavType.LongType }
            )
        ) { backStack ->
            val code = backStack.arguments?.getString("code") ?: "A"
            val startedAt = backStack.arguments?.getLong("startedAt") ?: System.currentTimeMillis()
            val workout = WorkoutCatalog.byCode(code) ?: WorkoutCatalog.A
            WorkoutScreen(
                workout = workout,
                trainingStartedAt = startedAt,
                vm = vm,
                onComplete = { nav.navigate("home") { popUpTo("home") { inclusive = true } } },
                onBack = { nav.popBackStack("home", false) }
            )
        }
        composable("stats") { StatsScreen(vm) { nav.popBackStack() } }
        composable("settings") { SettingsScreen { nav.popBackStack() } }
    }
}
