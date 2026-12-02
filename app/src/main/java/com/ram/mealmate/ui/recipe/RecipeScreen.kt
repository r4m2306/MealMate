package com.ram.mealmate.ui.recipe

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ram.mealmate.R
import com.ram.mealmate.data.FakeRecipeCatalogRepository
import com.ram.mealmate.domain.CatalogRecipe
import com.ram.mealmate.domain.RecipeCategory
import com.ram.mealmate.ui.components.FormErrorBanner
import com.ram.mealmate.ui.components.AssetThumbnail
import com.ram.mealmate.ui.components.recipeThumbnailAsset
import com.ram.mealmate.ui.components.MealMateCard
import com.ram.mealmate.ui.components.MealMateSearchBar
import com.ram.mealmate.ui.theme.MealMateTheme
import com.ram.mealmate.ui.theme.accentTextColor
import com.ram.mealmate.ui.theme.pageBackgroundColor
import com.ram.mealmate.ui.util.formatPeso
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

private val ScreenPadding = 16.dp

/**
 * Recipe catalog (Recipes tab).
 *
 * @param bottomBar reserves the space covered by the app's bottom navigation bar.
 * @param scrollToTop emits when the already-selected Recipes tab is tapped again.
 */
@Composable
fun RecipeScreen(
    onRecipeClick: (String) -> Unit,
    onMyRecipesClick: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
    scrollToTop: Flow<Unit> = emptyFlow(),
    viewModel: RecipeViewModel = viewModel(factory = RecipeViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val gridState = rememberLazyGridState()
    LaunchedEffect(scrollToTop) {
        scrollToTop.collect { gridState.animateScrollToItem(0) }
    }
    RecipeContent(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onCategoryChange = viewModel::onCategoryChange,
        onExitCookAtHome = viewModel::onExitCookAtHome,
        onToggleSaved = viewModel::onToggleSaved,
        onRecipeClick = onRecipeClick,
        onMyRecipesClick = onMyRecipesClick,
        bottomBar = bottomBar,
        gridState = gridState,
    )
}

@Composable
fun RecipeContent(
    state: RecipeUiState,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (RecipeCategory?) -> Unit,
    onExitCookAtHome: () -> Unit,
    onToggleSaved: (String) -> Unit,
    onRecipeClick: (String) -> Unit,
    onMyRecipesClick: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
    gridState: LazyGridState = rememberLazyGridState(),
) {
    Scaffold(
        containerColor = pageBackgroundColor(),
        contentColor = MaterialTheme.colorScheme.onBackground,
        bottomBar = bottomBar,
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .imePadding(),
        ) {
            // Search and chips stay put, so they're usable however far the grid is scrolled.
            Row(
                modifier = Modifier.padding(start = ScreenPadding, end = 8.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MealMateSearchBar(
                    query = state.query,
                    onQueryChange = onQueryChange,
                    placeholder = stringResource(R.string.recipes_search_hint),
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onMyRecipesClick) {
                    Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = stringResource(R.string.home_title))
                }
            }
            CategoryChips(selected = state.category, onSelect = onCategoryChange)

            val recipes = state.visibleRecipes
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                state = gridState,
                modifier = Modifier.fillMaxSize(),
                // The bottom inset is content padding, so cards scroll behind the bar's rounded corners.
                contentPadding = PaddingValues(
                    start = ScreenPadding,
                    end = ScreenPadding,
                    top = 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 24.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.cookAtHome) {
                    item(key = "cook_at_home", span = { GridItemSpan(maxLineSpan) }) {
                        CookAtHomeBanner(budgetLeft = state.budgetLeft, onClose = onExitCookAtHome)
                    }
                }
                if (state.loadError != null) {
                    item(key = "error", span = { GridItemSpan(maxLineSpan) }) {
                        FormErrorBanner(stringResource(state.loadError))
                    }
                }
                when {
                    recipes == null -> Unit
                    recipes.isEmpty() -> item(key = "empty", span = { GridItemSpan(maxLineSpan) }) { NoRecipesFound() }
                    else -> items(recipes, key = { it.id }) { recipe ->
                        RecipeGridCard(
                            recipe = recipe,
                            saved = recipe.id in state.savedIds,
                            onToggleSaved = { onToggleSaved(recipe.id) },
                            onClick = { onRecipeClick(recipe.id) },
                        )
                    }
                }
            }
        }
    }
}

@get:StringRes
private val RecipeCategory.label: Int
    get() = when (this) {
        RecipeCategory.Breakfast -> R.string.category_breakfast
        RecipeCategory.Lunch -> R.string.category_lunch
        RecipeCategory.Dinner -> R.string.category_dinner
        RecipeCategory.BudgetFriendly -> R.string.category_budget
        RecipeCategory.Healthy -> R.string.category_healthy
    }

@Composable
private fun CategoryChips(selected: RecipeCategory?, onSelect: (RecipeCategory?) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(listOf(null) + RecipeCategory.entries) { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onSelect(category) },
                label = { Text(stringResource(category?.label ?: R.string.category_all)) },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        }
    }
}

@Composable
private fun CookAtHomeBanner(budgetLeft: Double?, onClose: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp)) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.recipes_cook_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.recipes_cook_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.home_budget_left, budgetLeft?.let { formatPeso(it) } ?: "—"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_show_all_recipes))
            }
        }
    }
}

@Composable
internal fun RecipeGridCard(
    recipe: CatalogRecipe,
    saved: Boolean,
    onToggleSaved: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MealMateCard(modifier = modifier, onClick = onClick, contentPadding = 10.dp) {
        Box {
            AssetThumbnail(
                assetPath = recipeThumbnailAsset(recipe.id),
                placeholderIcon = Icons.Outlined.Restaurant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
            )
            HeartButton(
                saved = saved,
                onClick = onToggleSaved,
                size = 36.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = recipe.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            RatingLabel(recipe.rating)
            Spacer(Modifier.width(10.dp))
            IconLabel(Icons.Outlined.Schedule, stringResource(R.string.recipe_minutes, recipe.minutes))
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = formatPeso(recipe.cost),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = accentTextColor(),
        )
    }
}

@Composable
private fun NoRecipesFound() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Outlined.SearchOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.recipes_none_found),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private val previewState = RecipeUiState(
    recipes = FakeRecipeCatalogRepository.SAMPLE_RECIPES,
    savedIds = setOf("chicken-adobo"),
    budgetLeft = 350.0,
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun RecipeScreenPreview() {
    MealMateTheme(darkTheme = false) { RecipeContent(previewState, {}, {}, {}, {}, {}, {}) }
}

@Preview(name = "Recipes – Cook at Home", showBackground = true, showSystemUi = true)
@Composable
private fun RecipeCookAtHomePreview() {
    MealMateTheme(darkTheme = false) { RecipeContent(previewState.copy(cookAtHome = true), {}, {}, {}, {}, {}, {}) }
}

@Preview(name = "Recipes – empty, dark", showBackground = true, showSystemUi = true)
@Composable
private fun RecipeEmptyPreview() {
    MealMateTheme(darkTheme = true) { RecipeContent(previewState.copy(query = "sushi"), {}, {}, {}, {}, {}, {}) }
}
