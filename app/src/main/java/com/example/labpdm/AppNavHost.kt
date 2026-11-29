package com.example.labpdm

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.labpdm.auth.LoginScreen
import com.example.labpdm.todo.ui.item.ItemScreen
import com.example.labpdm.todo.ui.items.ItemsScreen

@Composable
fun AppNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val isLoggedIn = container.tokenStore.token != null
    val startDestination = remember { if (isLoggedIn) "items" else "login" }

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") { LoginScreen() }
        composable("items") {
            ItemsScreen(
                onItemClick = { id -> if (id != null) navController.navigate("item/$id") },
                onAddItem = { navController.navigate("item") },
                onLogout = { container.logout() }
            )
        }
        composable("item") {
            ItemScreen(itemId = null, onClose = { navController.popBackStack() })
        }
        composable("item/{id}") { entry ->
            ItemScreen(
                itemId = entry.arguments?.getString("id"),
                onClose = { navController.popBackStack() }
            )
        }
    }

    // follows login, logout and an expired token
    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn) container.itemRepository.clearCache()
        val onLogin = navController.currentDestination?.route == "login"
        if (isLoggedIn == onLogin) {
            navController.navigate(if (isLoggedIn) "items" else "login") {
                // drops the old screens and their ViewModels, which also stops the list polling
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }
}
