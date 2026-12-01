package com.ram.mealmate.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ram.mealmate.R
import com.ram.mealmate.data.AuthRepository
import com.ram.mealmate.ui.home.HomeScreen
import com.ram.mealmate.ui.recipe.CatalogDetailScreen
import com.ram.mealmate.ui.recipe.CookingModeScreen
import com.ram.mealmate.ui.recipe.RecipeScreen
import com.ram.mealmate.ui.screens.auth.LoginScreen
import com.ram.mealmate.ui.screens.auth.SignUpScreen
import com.ram.mealmate.ui.screens.home.HomeScreen as RecipeListScreen
import com.ram.mealmate.ui.screens.onboarding.OnboardingScreen
import com.ram.mealmate.ui.screens.placeholder.PlaceholderScreen
import com.ram.mealmate.ui.screens.recipe.RecipeDetailScreen
import com.ram.mealmate.ui.screens.recipe.RecipeEditorScreen
import com.ram.mealmate.ui.screens.splash.SplashScreen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

@Composable
fun MealMateNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes.SPLASH
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = BottomTab.fromRoute(backStackEntry?.destination?.route)
    // Keeps the right tab highlighted while the bar slides away.
    var lastTab by remember { mutableStateOf(BottomTab.Home) }
    LaunchedEffect(currentTab) { if (currentTab != null) lastTab = currentTab }

    val tabReselected = remember { MutableSharedFlow<BottomTab>(extraBufferCapacity = 1) }

    Box(modifier) {
        MealMateNavHost(
            navController = navController,
            startDestination = startDestination,
            tabReselected = tabReselected,
            modifier = Modifier.fillMaxSize(),
        )

        // Back on any other tab goes Home, keeping that tab's state. Declared after the NavHost so it
        // wins over its default back handling, which would discard the state.
        BackHandler(enabled = currentTab != null && currentTab != BottomTab.Home) {
            navController.navigateToTab(BottomTab.Home)
        }

        // Drawn over the NavHost, so the bar itself animates between tabs instead of being recreated.
        AnimatedVisibility(
            visible = currentTab != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            BottomNavBar(
                selectedTab = currentTab ?: lastTab,
                onTabClick = { tab ->
                    // While the bar is sliding away a tap must not pull the user off the new screen.
                    if (currentTab != null) {
                        if (tab == currentTab) tabReselected.tryEmit(tab) else navController.navigateToTab(tab)
                    }
                },
            )
        }
    }
}

@Composable
private fun MealMateNavHost(
    navController: NavHostController,
    startDestination: String,
    tabReselected: Flow<BottomTab>,
    modifier: Modifier = Modifier,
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
                onNotificationsClick = { navController.navigateOnce(Routes.NOTIFICATIONS) },
                onCookAtHomeClick = { navController.navigateToCookAtHome() },
                onCreateClick = { navController.navigateOnce(Routes.CREATE_POST) },
                onMealTrackerClick = { navController.navigateToTab(BottomTab.MealTracker) },
                onFoodClick = { id -> navController.navigateOnce(Routes.catalogDetail(id)) },
                onFoodCastClick = { navController.navigateToTab(BottomTab.FoodCast) },
                bottomBar = { Spacer(Modifier.height(bottomNavBarHeight())) },
                scrollToTop = remember { tabReselected.filter { it == BottomTab.Home }.map {} },
            )
        }

        composable(
            route = Routes.RECIPES,
            arguments = listOf(
                navArgument(Routes.ARG_COOK_AT_HOME) {
                    type = NavType.BoolType
                    defaultValue = false
                }
            ),
        ) {
            RecipeScreen(
                onRecipeClick = { id -> navController.navigateOnce(Routes.catalogDetail(id)) },
                onMyRecipesClick = { navController.navigateOnce(Routes.MY_RECIPES) },
                bottomBar = { Spacer(Modifier.height(bottomNavBarHeight())) },
                scrollToTop = remember { tabReselected.filter { it == BottomTab.Recipes }.map {} },
            )
        }

        composable(Routes.MY_RECIPES) {
            RecipeListScreen(
                onAddRecipe = { navController.navigate(Routes.recipeEditor()) },
                onRecipeClick = { id -> navController.navigate(Routes.recipeDetail(id)) },
                onLoggedOut = { navController.navigateToLoginAfterLogout() },
                onBack = { navController.popBackStack() },
            )
        }

        listOf(BottomTab.FoodCast, BottomTab.MealTracker, BottomTab.Profile).forEach { tab ->
            composable(tab.route) {
                AboveBottomBar { PlaceholderScreen(stringResource(tab.label)) }
            }
        }

        composable(Routes.NOTIFICATIONS) {
            PlaceholderScreen(stringResource(R.string.title_notifications), onBack = { navController.popBackStack() })
        }

        composable(Routes.CREATE_POST) {
            PlaceholderScreen(stringResource(R.string.title_create_post), onBack = { navController.popBackStack() })
        }

        composable(
            route = Routes.CATALOG_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_RECIPE_ID) { type = NavType.StringType }),
        ) { entry ->
            CatalogDetailScreen(
                onBack = { navController.popOnce(entry) },
                onStartCooking = { id -> navController.navigateOnce(Routes.cookingMode(id)) },
            )
        }

        composable(
            route = Routes.COOKING_MODE,
            arguments = listOf(navArgument(Routes.ARG_RECIPE_ID) { type = NavType.StringType }),
        ) { entry ->
            CookingModeScreen(onClose = { navController.popOnce(entry) })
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

/** Navigate without stacking a second copy when the user double-taps. */
private fun NavHostController.navigateOnce(route: String) = navigate(route) { launchSingleTop = true }

/** Leave [entry]'s screen; ignored once it's already leaving, so a double-tap can't pop two screens. */
private fun NavHostController.popOnce(entry: NavBackStackEntry) {
    if (currentBackStackEntry?.id == entry.id) popBackStack()
}

/** Keeps a tab's content clear of the bottom bar. */
@Composable
private fun AboveBottomBar(content: @Composable () -> Unit) {
    val padding = PaddingValues(bottom = bottomNavBarHeight())
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(padding)
            .consumeWindowInsets(padding),
    ) { content() }
}

/**
 * Switch tabs, keeping each tab's state. Home is always at the bottom of the stack while signed in.
 * It stands in for the graph's start destination, which is the splash screen and is already gone.
 */
private fun NavHostController.navigateToTab(tab: BottomTab) {
    // Cook at Home is a one-off visit: saving it would bring its banner back on the plain Recipes tab.
    val keepState = currentBackStackEntry?.arguments?.getBoolean(Routes.ARG_COOK_AT_HOME) != true
    if (tab == BottomTab.Home) {
        popBackStack(Routes.HOME, inclusive = false, saveState = keepState)
        return
    }
    navigate(if (tab == BottomTab.Recipes) Routes.recipes() else tab.route) {
        popUpTo(Routes.HOME) { saveState = keepState }
        launchSingleTop = true
        restoreState = true
    }
}

/** Open the Recipes tab in Cook at Home mode. Not restored, or the saved plain tab would open instead. */
private fun NavHostController.navigateToCookAtHome() {
    navigate(Routes.recipes(cookAtHome = true)) {
        popUpTo(Routes.HOME)
        launchSingleTop = true
    }
}

/** Go to Login, dropping every screen and every tab's saved state so none of it leaks to the next user. */
private fun NavHostController.navigateToLoginAfterLogout() {
    // Home is never saved: it stays on the stack and is popped below.
    BottomTab.entries.filter { it != BottomTab.Home }.forEach { clearBackStack(it.route) }
    navigate(Routes.LOGIN) {
        popUpTo(graph.id) { inclusive = true }
    }
}

/** Go to Home and clear the whole auth flow from the back stack. */
private fun NavHostController.navigateToHome() {
    navigate(Routes.HOME) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
