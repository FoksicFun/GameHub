package com.example.gamehub.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gamehub.data.GameRepository
import com.example.gamehub.ui.screens.AboutDeveloperScreen
import com.example.gamehub.ui.screens.CatalogScreen
import com.example.gamehub.ui.screens.FavoritesScreen
import com.example.gamehub.ui.screens.GameDetailScreen
import com.example.gamehub.ui.screens.MainScreen

object Routes {
    const val MAIN = "main"
    const val CATALOG = "catalog?genre={genre}"
    const val ABOUT = "about"
    const val GAME_DETAIL = "game_detail/{gameId}"
    const val FAVORITES = "favorites"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.MAIN) {
        composable(Routes.MAIN) {
            MainScreen(
                onNavigateToCatalog = { navController.navigate(Routes.CATALOG) },
                onNavigateToFavorites = { navController.navigate(Routes.FAVORITES) },
                onNavigateToAbout = { navController.navigate(Routes.ABOUT) }
            )
        }

        composable(
            route = Routes.CATALOG,
            arguments = listOf(navArgument("genre") { type = NavType.StringType; defaultValue = "" })
        ) { backStackEntry ->
            val genre = backStackEntry.arguments?.getString("genre") ?: ""
            CatalogScreen(
                initialGenre = genre,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToFavorites = { navController.navigate(Routes.FAVORITES) },
                onNavigateToAbout = { navController.navigate(Routes.ABOUT) },
                onGameClick = { game -> navController.navigate("game_detail/${game.id}") }
            )
        }

        composable(Routes.ABOUT) {
            AboutDeveloperScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.GAME_DETAIL,
            arguments = listOf(navArgument("gameId") { type = NavType.IntType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getInt("gameId") ?: 0
            val game = GameRepository.games.find { it.id == gameId }
            if (game != null) {
                GameDetailScreen(
                    game = game,
                    onNavigateBack = { navController.popBackStack() },
                    onGenreClick = { genre ->
                        navController.navigate("catalog?genre=$genre")
                    }
                )
            } else {
                navController.popBackStack()
            }
        }

        composable(Routes.FAVORITES) {
            FavoritesScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAbout = { navController.navigate(Routes.ABOUT) },
                onGameClick = { game -> navController.navigate("game_detail/${game.id}") }
            )
        }
    }
}