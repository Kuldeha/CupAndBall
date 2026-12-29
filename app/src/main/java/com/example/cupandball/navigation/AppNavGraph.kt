package com.example.cupandball.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cupandball.model.Difficulty
import com.example.cupandball.ui.screens.AuthorsScreen
import com.example.cupandball.ui.screens.GameScreen
import com.example.cupandball.ui.screens.MenuScreen
import com.example.cupandball.ui.screens.RecordsScreen
import com.example.cupandball.ui.screens.ResultScreen

object Routes {
    const val MENU = "menu"
    const val GAME = "game/{difficulty}"
    const val RESULT = "result/{score}/{rounds}/{difficulty}"
    const val AUTHORS = "authors"
    const val RECORDS = "records"

    fun game(difficulty: Difficulty) = "game/${difficulty.name}"
    fun result(score: Int, rounds: Int, difficulty: Difficulty) =
        "result/$score/$rounds/${difficulty.name}"
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.MENU) {
        composable(Routes.MENU) {
            MenuScreen(
                onStartGame = { difficulty ->
                    navController.navigate(Routes.game(difficulty))
                },
                onOpenAuthors = { navController.navigate(Routes.AUTHORS) },
                onOpenRecords = { navController.navigate(Routes.RECORDS) }
            )
        }

        composable(
            route = Routes.GAME,
            arguments = listOf(navArgument("difficulty") { type = NavType.StringType })
        ) { backStackEntry ->
            val diffName = backStackEntry.arguments?.getString("difficulty") ?: Difficulty.EASY.name
            val difficulty = runCatching { Difficulty.valueOf(diffName) }.getOrDefault(Difficulty.EASY)

            GameScreen(
                difficulty = difficulty,
                onGameFinished = { score, rounds ->
                    navController.navigate(Routes.result(score, rounds, difficulty)) {
                        popUpTo(Routes.MENU)
                    }
                },
                onBackToMenu = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.RESULT,
            arguments = listOf(
                navArgument("score") { type = NavType.IntType },
                navArgument("rounds") { type = NavType.IntType },
                navArgument("difficulty") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val score = backStackEntry.arguments?.getInt("score") ?: 0
            val rounds = backStackEntry.arguments?.getInt("rounds") ?: 1
            val diffName = backStackEntry.arguments?.getString("difficulty") ?: Difficulty.EASY.name
            val difficulty = runCatching { Difficulty.valueOf(diffName) }.getOrDefault(Difficulty.EASY)

            ResultScreen(
                score = score,
                rounds = rounds,
                difficulty = difficulty,
                onPlayAgain = {
                    navController.navigate(Routes.game(difficulty)) {
                        popUpTo(Routes.MENU)
                    }
                },
                onBackToMenu = {
                    navController.popBackStack(Routes.MENU, inclusive = false)
                }
            )
        }

        composable(Routes.AUTHORS) {
            AuthorsScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.RECORDS) {
            RecordsScreen(onBack = { navController.popBackStack() })
        }
    }
}