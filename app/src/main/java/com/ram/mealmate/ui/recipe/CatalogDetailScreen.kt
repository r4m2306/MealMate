package com.ram.mealmate.ui.recipe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ram.mealmate.R
import com.ram.mealmate.data.FakeRecipeCatalogRepository
import com.ram.mealmate.domain.CatalogRecipe
import com.ram.mealmate.domain.Ingredient
import com.ram.mealmate.domain.RecipeReview
import com.ram.mealmate.ui.components.CompactFilledButton
import com.ram.mealmate.ui.components.CompactOutlinedButton
import com.ram.mealmate.ui.components.AssetThumbnail
import com.ram.mealmate.ui.components.recipeThumbnailAsset
import com.ram.mealmate.ui.components.MealMateCard
import com.ram.mealmate.ui.theme.Charcoal
import com.ram.mealmate.ui.theme.MealMateTheme
import com.ram.mealmate.ui.theme.SageGreen
import com.ram.mealmate.ui.theme.StarAmber
import com.ram.mealmate.ui.theme.accentTextColor
import com.ram.mealmate.ui.theme.cardSurfaceColor
import com.ram.mealmate.ui.theme.pageBackgroundColor
import com.ram.mealmate.ui.util.formatPeso
import com.ram.mealmate.ui.util.formatQuantity

/** Detail of a catalog recipe. (The user's own recipes use screens/recipe/RecipeDetailScreen.) */
@Composable
fun CatalogDetailScreen(
    onBack: () -> Unit,
    onStartCooking: (String) -> Unit,
    viewModel: CatalogDetailViewModel = viewModel(factory = CatalogDetailViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message -> snackbarHostState.showSnackbar(context.getString(message)) }
    }
    CatalogDetailContent(
        state = state,
        onBack = onBack,
        onToggleSaved = viewModel::onToggleSaved,
        onServingsChange = viewModel::onServingsChange,
        onToggleIngredient = viewModel::onToggleIngredient,
        onAddToTracker = viewModel::onAddToTracker,
        onStartCooking = { state.recipe?.let { onStartCooking(it.id) } },
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun CatalogDetailContent(
    state: CatalogDetailUiState,
    onBack: () -> Unit,
    onToggleSaved: () -> Unit,
    onServingsChange: (Int) -> Unit,
    onToggleIngredient: (Int) -> Unit,
    onAddToTracker: () -> Unit,
    onStartCooking: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val recipe = state.recipe
    Scaffold(
        containerColor = pageBackgroundColor(),
        contentColor = MaterialTheme.colorScheme.onBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (recipe != null) {
                ActionBar(
                    addEnabled = !state.isAddingMeal,
                    onAddToTracker = onAddToTracker,
                    onStartCooking = onStartCooking,
                )
            }
        },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                recipe != null -> RecipeBody(state, recipe, onServingsChange, onToggleIngredient)
                state.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary,
                )
                else -> Text(
                    text = stringResource(state.loadError ?: R.string.error_generic),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp),
                )
            }
            // Pinned over the image, so Back is always reachable.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                CircleIconButton(
                    icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    onClick = onBack,
                )
                if (recipe != null) HeartButton(saved = state.isSaved, onClick = onToggleSaved)
            }
        }
    }
}

@Composable
private fun RecipeBody(
    state: CatalogDetailUiState,
    recipe: CatalogRecipe,
    onServingsChange: (Int) -> Unit,
    onToggleIngredient: (Int) -> Unit,
) {
    val itemModifier = Modifier.padding(horizontal = 16.dp)
    val servings = state.servings ?: recipe.servings
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "image") {
            AssetThumbnail(
                assetPath = recipeThumbnailAsset(recipe.id),
                placeholderIcon = Icons.Outlined.Restaurant,
                modifier = itemModifier
                    .fillMaxWidth()
                    .height(260.dp),
            )
        }
        item(key = "summary") { Summary(recipe, servings, state.cost, itemModifier) }
        item(key = "servings") { ServingsStepper(servings, onServingsChange, itemModifier) }
        item(key = "ingredients") {
            MealMateCard(modifier = itemModifier.fillMaxWidth()) {
                SectionTitle(stringResource(R.string.label_ingredients))
                Spacer(Modifier.height(4.dp))
                state.ingredients.forEachIndexed { index, ingredient ->
                    IngredientRow(
                        ingredient = ingredient,
                        checked = index in state.checkedIngredients,
                        onToggle = { onToggleIngredient(index) },
                    )
                }
            }
        }
        item(key = "steps") {
            MealMateCard(modifier = itemModifier.fillMaxWidth()) {
                SectionTitle(stringResource(R.string.label_steps))
                recipe.steps.forEachIndexed { index, step ->
                    Spacer(Modifier.height(12.dp))
                    StepRow(number = index + 1, text = step)
                }
            }
        }
        item(key = "reviews_title") {
            SectionTitle(stringResource(R.string.recipe_reviews), itemModifier)
        }
        itemsIndexed(recipe.reviews) { _, review -> ReviewCard(review, itemModifier) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Summary(recipe: CatalogRecipe, servings: Int, cost: Double, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = recipe.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(6.dp))
        // Wraps onto a second line at large font sizes.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RatingLabel(recipe.rating)
                Spacer(Modifier.width(4.dp))
                Text(
                    text = pluralStringResource(R.plurals.review_count, recipe.reviewCount, recipe.reviewCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconLabel(Icons.Outlined.Schedule, stringResource(R.string.recipe_minutes, recipe.minutes))
            IconLabel(Icons.Outlined.Group, pluralStringResource(R.plurals.recipe_servings, servings, servings))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.detail_estimated_cost, formatPeso(cost)),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = accentTextColor(),
        )
    }
}

@Composable
private fun ServingsStepper(servings: Int, onServingsChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    MealMateCard(modifier = modifier.fillMaxWidth(), contentPadding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.recipe_servings_label),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            OutlinedIconButton(
                onClick = { onServingsChange(servings - 1) },
                enabled = servings > CatalogDetailViewModel.MIN_SERVINGS,
            ) {
                Icon(Icons.Outlined.Remove, contentDescription = stringResource(R.string.cd_fewer_servings))
            }
            Text(
                text = servings.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 44.dp),
            )
            OutlinedIconButton(
                onClick = { onServingsChange(servings + 1) },
                enabled = servings < CatalogDetailViewModel.MAX_SERVINGS,
            ) {
                Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.cd_more_servings))
            }
        }
    }
}

@Composable
private fun IngredientRow(ingredient: Ingredient, checked: Boolean, onToggle: () -> Unit) {
    val amount = ingredient.quantity?.let { "${formatQuantity(it)} ${ingredient.unit}".trim() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() })
            .heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Spacer(Modifier.width(12.dp))
        Text(
            text = if (amount != null) {
                "$amount ${ingredient.name}"
            } else {
                stringResource(R.string.recipe_to_taste, ingredient.name)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            textDecoration = if (checked) TextDecoration.LineThrough else null,
        )
    }
}

@Composable
private fun StepRow(number: Int, text: String) {
    Row {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(SageGreen, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Charcoal,
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .weight(1f)
                .padding(top = 4.dp),
        )
    }
}

@Composable
private fun ReviewCard(review: RecipeReview, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.cd_star_rating, review.rating)
    MealMateCard(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = review.author,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Row(Modifier.clearAndSetSemantics { contentDescription = description }) {
                repeat(5) { index ->
                    Icon(
                        imageVector = if (index < review.rating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = null,
                        tint = StarAmber,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(text = review.comment, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ActionBar(addEnabled: Boolean, onAddToTracker: () -> Unit, onStartCooking: () -> Unit) {
    Surface(color = cardSurfaceColor(), shadowElevation = 8.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CompactOutlinedButton(
                text = stringResource(R.string.recipe_add_to_tracker),
                onClick = onAddToTracker,
                enabled = addEnabled,
                modifier = Modifier.weight(1f),
            )
            CompactFilledButton(
                text = stringResource(R.string.recipe_start_cooking),
                onClick = onStartCooking,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = modifier.semantics { heading() },
    )
}

private val previewState = CatalogDetailUiState(
    isLoading = false,
    recipe = FakeRecipeCatalogRepository.SAMPLE_RECIPES.first(),
    servings = 4,
    isSaved = true,
    checkedIngredients = setOf(1),
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CatalogDetailPreview() {
    MealMateTheme(darkTheme = false) { CatalogDetailContent(previewState, {}, {}, {}, {}, {}, {}) }
}

@Preview(name = "Recipe detail – full, dark", showBackground = true, heightDp = 1500)
@Composable
private fun CatalogDetailDarkPreview() {
    MealMateTheme(darkTheme = true) { CatalogDetailContent(previewState, {}, {}, {}, {}, {}, {}) }
}
