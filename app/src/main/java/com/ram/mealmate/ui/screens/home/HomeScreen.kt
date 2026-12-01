package com.ram.mealmate.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ram.mealmate.R
import com.ram.mealmate.domain.Recipe
import com.ram.mealmate.ui.components.LogoutDialog
import com.ram.mealmate.ui.components.MoodChip
import com.ram.mealmate.ui.components.PrimaryOutlinedButton
import com.ram.mealmate.ui.theme.MealMateTheme
import com.ram.mealmate.ui.util.formatPeso

/** The signed-in user's own recipe list (Read). */
@Composable
fun HomeScreen(
    onAddRecipe: () -> Unit,
    onRecipeClick: (String) -> Unit,
    onLoggedOut: () -> Unit,
    onBack: (() -> Unit)? = null,
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    HomeContent(
        state = state,
        firstName = viewModel.firstName,
        onAddRecipe = onAddRecipe,
        onRecipeClick = onRecipeClick,
        onRetry = viewModel::retry,
        onLogout = { confirmLogout = true },
        onBack = onBack,
    )
    if (confirmLogout) {
        LogoutDialog(
            onConfirm = {
                confirmLogout = false
                viewModel.logout()
                onLoggedOut()
            },
            onDismiss = { confirmLogout = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    state: RecipeListUiState,
    firstName: String?,
    onAddRecipe: () -> Unit,
    onRecipeClick: (String) -> Unit,
    onRetry: () -> Unit,
    onLogout: () -> Unit,
    onBack: (() -> Unit)? = null,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.home_title), fontWeight = FontWeight.Bold)
                        Text(
                            text = if (firstName != null) {
                                stringResource(R.string.home_greeting_name, firstName)
                            } else {
                                stringResource(R.string.home_greeting)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(
                            Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = stringResource(R.string.action_logout),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddRecipe,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.action_add_recipe))
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (state) {
                RecipeListUiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary,
                )

                RecipeListUiState.Empty -> MessageState(
                    icon = Icons.Outlined.RestaurantMenu,
                    title = stringResource(R.string.recipes_empty_title),
                    body = stringResource(R.string.recipes_empty_body),
                    actionLabel = stringResource(R.string.action_add_recipe),
                    onAction = onAddRecipe,
                )

                is RecipeListUiState.Error -> MessageState(
                    icon = Icons.Outlined.CloudOff,
                    title = stringResource(R.string.recipes_error_title),
                    body = stringResource(state.message),
                    actionLabel = stringResource(R.string.action_retry),
                    onAction = onRetry,
                )

                is RecipeListUiState.Success -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    // Bottom padding keeps the last card clear of the FAB.
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.recipes, key = { it.id }) { recipe ->
                        RecipeCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeCard(recipe: Recipe, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = recipe.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatPeso(recipe.estimatedCost),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (recipe.mood.isNotBlank()) {
                    MoodChip(recipe.mood)
                    Spacer(Modifier.width(10.dp))
                }
                Text(
                    text = pluralStringResource(R.plurals.ingredient_count, recipe.ingredients.size, recipe.ingredients.size) +
                        " · " +
                        pluralStringResource(R.plurals.step_count, recipe.steps.size, recipe.steps.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Centered icon + message + action; used for the empty and error states. */
@Composable
private fun MessageState(
    icon: ImageVector,
    title: String,
    body: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        PrimaryOutlinedButton(text = actionLabel, onClick = onAction, modifier = Modifier.width(220.dp))
    }
}

private val previewRecipes = listOf(
    Recipe(id = "1", title = "Chicken Adobo", ingredients = List(6) { "" }, steps = List(4) { "" }, estimatedCost = 250.0, mood = "Comfort"),
    Recipe(id = "2", title = "Garden Salad", ingredients = List(5) { "" }, steps = List(2) { "" }, estimatedCost = 120.0, mood = "Healthy"),
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeListPreview() {
    MealMateTheme(darkTheme = false) {
        HomeContent(RecipeListUiState.Success(previewRecipes), "Ram", {}, {}, {}, {})
    }
}

@Preview(name = "Home – empty", showBackground = true, showSystemUi = true)
@Composable
private fun HomeEmptyPreview() {
    MealMateTheme(darkTheme = false) {
        HomeContent(RecipeListUiState.Empty, "Ram", {}, {}, {}, {})
    }
}
