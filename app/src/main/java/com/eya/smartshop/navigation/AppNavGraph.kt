package com.eya.smartshop.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.eya.smartshop.ui.screens.ProductFormScreen
import com.eya.smartshop.ui.screens.ProductListScreen
import com.eya.smartshop.ui.screens.StatsScreen
import com.eya.smartshop.viewmodel.ProductViewModel

/**
 * Routes de navigation de l'application.
 */
sealed class Screen(val route: String) {
    object ProductList : Screen("product_list")
    object ProductForm : Screen("product_form/{productId}") {
        fun createRoute(productId: Long = 0) = "product_form/$productId"
    }
    object Stats : Screen("stats")
}

/**
 * Configuration du graphe de navigation.
 */
@Composable
fun AppNavGraph(
    navController: NavHostController,
    viewModel: ProductViewModel = viewModel()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.ProductList.route
    ) {
        // Écran liste des produits
        composable(Screen.ProductList.route) {
            ProductListScreen(
                viewModel = viewModel,
                onAddProduct = {
                    navController.navigate(Screen.ProductForm.createRoute(0))
                },
                onEditProduct = { productId ->
                    navController.navigate(Screen.ProductForm.createRoute(productId))
                },
                onNavigateToStats = {
                    navController.navigate(Screen.Stats.route)
                }
            )
        }

        // Écran formulaire produit (ajout/édition)
        composable(
            route = Screen.ProductForm.route,
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: 0L
            ProductFormScreen(
                viewModel = viewModel,
                productId = if (productId > 0) productId else null,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Écran statistiques
        composable(Screen.Stats.route) {
            StatsScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
