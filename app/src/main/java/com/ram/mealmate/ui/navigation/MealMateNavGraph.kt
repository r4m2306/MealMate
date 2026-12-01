package com.ram.mealmate.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ram.mealmate.data.AuthRepository
import com.ram.mealmate.ui.screens.auth.LoginScreen
import com.ram.mealmate.ui.screens.auth.SignUpScreen
import com.ram.mealmate.ui.screens.home.HomeScreen
import com.ram.mealmate.ui.screens.onboarding.OnboardingScreen
import com.ram.mealmate.ui.screens.recipe.RecipeDetailScreen
import com.ram.mealmate.ui.screens.recipe.RecipeEditorScreen
import com.ram.mealmate.ui.screens.splash.SplashScreen

@Composable
fun MealMateNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes.SPLASH
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onFinished = {
                    // Firebase keeps the user signed in between launches: skip onboarding/login if so.
                    val next = if (AuthRepository().isSignedIn) Routes.HOME else Routes.ONBOARDING
                    navController.navigate(next) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onGetStarted = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { navController.navigateToHome() },
                onSignUpClick = {
                    navController.navigate(Routes.SIGNUP) { launchSingleTop = true }
                }
            )
        }

        composable(Routes.SIGNUP) {
            SignUpScreen(onSignUpSuccess = { navController.navigateToHome() })
        }

        composable(Routes.HOME) {
            HomeScreen(
                onAddRecipe = { navController.navigate(Routes.recipeEditor()) },
                onRecipeClick = { id -> navController.navigate(Routes.recipeDetail(id)) },
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.RECIPE_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_RECIPE_ID) { type = NavType.StringType }),
        ) {
            RecipeDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(Routes.recipeEditor(id)) },
            )
        }

        composable(
            route = Routes.RECIPE_EDITOR,
            arguments = listOf(
                navArgument(Routes.ARG_RECIPE_ID) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            ),
        ) {
            RecipeEditorScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
    }
}

/** Go to Home and clear the whole auth flow from the back stack. */
private fun NavHostController.navigateToHome() {
    navigate(Routes.HOME) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
