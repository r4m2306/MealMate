package com.ram.mealmate.ui.screens.recipe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ram.mealmate.R
import com.ram.mealmate.domain.Recipe
import com.ram.mealmate.ui.components.FormErrorBanner
import com.ram.mealmate.ui.components.MoodChip
import com.ram.mealmate.ui.components.PrimaryOutlinedButton
import com.ram.mealmate.ui.theme.BrownAccent
import com.ram.mealmate.ui.theme.MealMateTheme
import com.ram.mealmate.ui.util.formatCost
import com.ram.mealmate.ui.util.formatDate

@Composable
fun RecipeDetailScreen(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    viewModel: RecipeDetailViewModel = viewModel(factory = RecipeDetailViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnBack by rememberUpdatedState(onBack)
    LaunchedEffect(state.deleted) {
        if (state.deleted) currentOnBack()
    }
    RecipeDetailContent(
        state = state,
        onBack = onBack,
        onEdit = { state.recipe?.let { onEdit(it.id) } },
        onDelete = viewModel::onDeleteClick,
        onRetry = viewModel::retry,
    )
    if (state.showDeleteConfirm) {
        DeleteRecipeDialog(
            recipeTitle = state.recipe?.title.orEmpty(),
            onConfirm = viewModel::confirmDelete,
            onDismiss = viewModel::onDismissDelete,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailContent(
    state: RecipeDetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
) {
    val canAct = state.recipe != null && !state.isDeleting
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    IconButton(onClick = onEdit, enabled = canAct) {
                        Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.action_edit))
                    }
                    IconButton(onClick = onDelete, enabled = canAct) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = if (canAct) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                state.isLoading || state.isDeleting -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary,
                )

                state.loadError != null -> CenteredMessage(
                    message = stringResource(state.loadError),
                    actionLabel = stringResource(R.string.action_retry),
                    onAction = onRetry,
                )

                state.notFound || state.recipe == null -> CenteredMessage(
                    message = stringResource(R.string.error_recipe_not_found),
                    actionLabel = stringResource(R.string.action_back),
                    onAction = onBack,
                )

                else -> RecipeBody(recipe = state.recipe, deleteError = state.deleteError)
            }
        }
    }
}

@Composable
private fun RecipeBody(recipe: Recipe, deleteError: Int?) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
    ) {
        deleteError?.let {
            FormErrorBanner(message = stringResource(it))
            Spacer(Modifier.height(16.dp))
        }
        Text(recipe.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (recipe.mood.isNotBlank()) {
                MoodChip(recipe.mood)
                Spacer(Modifier.width(12.dp))
            }
            Text(
                text = stringResource(R.string.detail_estimated_cost, formatCost(recipe.estimatedCost)),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = BrownAccent,
            )
        }
        recipe.createdAt?.let {
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.detail_created_on, formatDate(it)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        SectionHeader(stringResource(R.string.label_ingredients))
        recipe.ingredients.forEach { ingredient ->
            Row(Modifier.padding(vertical = 4.dp)) {
                Text("•", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp))
                Text(ingredient, style = MaterialTheme.typography.bodyLarge)
            }
        }

        SectionHeader(stringResource(R.string.label_steps))
        recipe.steps.forEachIndexed { index, step ->
            Row(Modifier.padding(vertical = 6.dp)) {
                Text(
                    text = "${index + 1}.",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.width(28.dp),
                )
                Text(step, style = MaterialTheme.typography.bodyLarge)
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun SectionHeader(text: String) {
    Spacer(Modifier.height(24.dp))
    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
    Spacer(Modifier.height(16.dp))
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun CenteredMessage(message: String, actionLabel: String, onAction: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(20.dp))
        PrimaryOutlinedButton(text = actionLabel, onClick = onAction, modifier = Modifier.size(width = 200.dp, height = 52.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun RecipeDetailPreview() {
    MealMateTheme(darkTheme = false) {
        RecipeDetailContent(
            state = RecipeDetailUiState(
                isLoading = false,
                recipe = Recipe(
                    id = "1", title = "Chicken Adobo",
                    ingredients = listOf("1 kg chicken", "1/2 cup soy sauce", "1/3 cup vinegar", "1 head garlic"),
                    steps = listOf("Marinate the chicken for 30 minutes.", "Simmer until tender.", "Reduce the sauce."),
                    estimatedCost = 250.0, mood = "Comfort", createdAt = 1_764_200_000_000,
                ),
            ),
            onBack = {}, onEdit = {}, onDelete = {}, onRetry = {},
        )
    }
}
