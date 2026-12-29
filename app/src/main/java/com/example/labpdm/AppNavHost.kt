package com.example.labpdm

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.ui.unit.IntOffset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.labpdm.auth.LoginScreen
import com.example.labpdm.sync.SyncWorker
import com.example.labpdm.todo.ui.item.ItemScreen
import com.example.labpdm.todo.ui.items.ItemsScreen

@Composable
fun AppNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val isLoggedIn = container.tokenStore.token != null
    val startDestination = remember { if (isLoggedIn) "items" else "login" }

    // screens slide in from the side and fade; going back reverses it
    val slide = tween<IntOffset>(durationMillis = 350)
    val fade = tween<Float>(durationMillis = 350)
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, slide) + fadeIn(fade)
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, slide) + fadeOut(fade)
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, slide) + fadeIn(fade)
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, slide) + fadeOut(fade)
        }
    ) {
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
        if (isLoggedIn) {
            // background sync: now, and every 15 minutes
            SyncWorker.schedulePeriodic(context)
            SyncWorker.syncNow(context)
        } else {
            container.clearUserData()
        }
        val onLogin = navController.currentDestination?.route == "login"
        if (isLoggedIn == onLogin) {
            navController.navigate(if (isLoggedIn) "items" else "login") {
                // drops the old screens and their ViewModels, which also stops the list refresh
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }
}
