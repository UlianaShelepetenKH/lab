
package com.example.lab1.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlin.reflect.typeOf

@OptIn(ExperimentalStdlibApi::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // Реєстрація власного типу для передачі UserProfile
    val profileTypeMap = mapOf(
        typeOf<UserProfile>() to UserProfileNavType
    )

    NavHost(
        navController = navController,
        startDestination = LoginRoute
    ) {

        // Екран входу
        composable<LoginRoute> {
            LoginScreen(
                onNavigateToHome = { enteredName ->
                    navController.navigate(
                        HomeRoute(username = enteredName)
                    )
                }
            )
        }

        // Екран зі списком персонажів
        composable<ItemsRoute> {
            ItemsScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // Головний екран з анімацією
        composable<HomeRoute>(
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(500)
                ) + fadeIn(animationSpec = tween(500))
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> -fullWidth },
                    animationSpec = tween(500)
                ) + fadeOut(animationSpec = tween(500))
            },
            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> -fullWidth },
                    animationSpec = tween(500)
                ) + fadeIn(animationSpec = tween(500))
            },
            popExitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(500)
                ) + fadeOut(animationSpec = tween(500))
            }
        ) { backStackEntry ->

            val homeRoute: HomeRoute =
                backStackEntry.toRoute()

            HomeScreen(
                username = homeRoute.username,

                // Повернення назад
                onNavigateBack = {
                    navController.popBackStack()
                },

                // Перехід до профілю
                onNavigateToProfile = {
                    navController.navigate(
                        ProfileRoute(
                            profile = UserProfile(
                                name = homeRoute.username,
                                email = "user@example.com",
                                age = 20
                            )
                        )
                    )
                },

                // Перехід до списку персонажів
                onNavigateToItems = {
                    navController.navigate(ItemsRoute)
                }
            )
        }

        // Екран профілю з власним NavType
        composable<ProfileRoute>(
            typeMap = profileTypeMap
        ) { backStackEntry ->

            val profileRoute: ProfileRoute =
                backStackEntry.toRoute()

            ProfileScreen(
                profile = profileRoute.profile,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
