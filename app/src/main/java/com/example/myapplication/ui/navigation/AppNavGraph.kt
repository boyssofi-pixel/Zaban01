package com.example.myapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.ui.screens.BookDetailScreen
import com.example.myapplication.ui.screens.HomeScreen
import com.example.myapplication.ui.screens.ReaderPlayerScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object BookDetail : Screen("book_detail/{bookId}") {
        fun createRoute(bookId: String) = "book_detail/$bookId"
    }
    object ReaderPlayer : Screen("reader_player/{bookId}/{chapterId}") {
        fun createRoute(bookId: String, chapterId: String) = "reader_player/$bookId/$chapterId"
    }
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(route = Screen.Home.route) {
            HomeScreen(
                onBookClick = { bookId ->
                    navController.navigate(Screen.BookDetail.createRoute(bookId))
                }
            )
        }

        composable(
            route = Screen.BookDetail.route,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
            BookDetailScreen(
                bookId = bookId,
                onBackClick = { navController.popBackStack() },
                onChapterClick = { bId, cId ->
                    navController.navigate(Screen.ReaderPlayer.createRoute(bId, cId))
                }
            )
        }

        composable(
            route = Screen.ReaderPlayer.route,
            arguments = listOf(
                navArgument("bookId") { type = NavType.StringType },
                navArgument("chapterId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
            val chapterId = backStackEntry.arguments?.getString("chapterId") ?: ""
            ReaderPlayerScreen(
                bookId = bookId,
                chapterId = chapterId,
                onBackClick = { navController.popBackStack() },
                onChapterSelect = { bId, cId ->
                    navController.navigate(Screen.ReaderPlayer.createRoute(bId, cId)) {
                        popUpTo(Screen.ReaderPlayer.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
