package com.ram.mealmate.ui.screens.recipe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ram.mealmate.R
import com.ram.mealmate.domain.RecipeMoods
import com.ram.mealmate.ui.components.FormErrorBanner
import com.ram.mealmate.ui.components.MealMateTextField
import com.ram.mealmate.ui.components.PrimaryOutlinedButton
import com.ram.mealmate.ui.theme.MealMateTheme

@Composable
fun RecipeEditorScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: RecipeEditorViewModel = viewModel(factory = RecipeEditorViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnSaved by rememberUpdatedState(onSaved)
    LaunchedEffect(state.saved) {
        if (state.saved) currentOnSaved()
    }
    RecipeEditorContent(
        state = state,
        onBack = onBack,
        onTitleChange = viewModel::onTitleChange,
        onIngredientsChange = viewModel::onIngredientsChange,
        onStepsChange = viewModel::onStepsChange,
        onCostChange = viewModel::onCostChange,
        onMoodSelect = viewModel::onMoodSelect,
        onSave = viewModel::save,
        onRetryLoad = { viewModel.retryLoad() },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecipeEditorContent(
    state: RecipeEditorUiState,
    onBack: () -> Unit,
    onTitleChange: (String) -> Unit,
    onIngredientsChange: (String) -> Unit,
    onStepsChange: (String) -> Unit,
    onCostChange: (String) -> Unit,
    onMoodSelect: (String) -> Unit,
    onSave: () -> Unit,
    onRetryLoad: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(if (state.isEditing) R.string.editor_title_edit else R.string.editor_title_add),
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    if (!state.isLoading && state.loadError == null) {
                        IconButton(onClick = onSave, enabled = !state.isSaving) {
                            Icon(Icons.Outlined.Check, contentDescription = stringResource(R.string.action_save))
                        }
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
                state.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary,
                )

                state.loadError != null -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(stringResource(state.loadError), textAlign = TextAlign.Center)
                    Spacer(Modifier.height(20.dp))
                    PrimaryOutlinedButton(text = stringResource(R.string.action_retry), onClick = onRetryLoad)
                }

                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                ) {
                    MealMateTextField(
                        value = state.title,
                        onValueChange = onTitleChange,
                        label = stringResource(R.string.label_recipe_title),
                        placeholder = stringResource(R.string.hint_recipe_title),
                        errorText = state.titleError?.let { stringResource(it, RecipeValidator.MAX_TITLE_LENGTH) },
                    )
                    Spacer(Modifier.height(16.dp))
                    MealMateTextField(
                        value = state.ingredients,
                        onValueChange = onIngredientsChange,
                        label = stringResource(R.string.label_ingredients),
                        placeholder = stringResource(R.string.hint_ingredients),
                        errorText = state.ingredientsError?.let { stringResource(it) },
                        singleLine = false,
                        minLines = 4,
                        imeAction = ImeAction.Default,
                    )
                    HelperText(stringResource(R.string.helper_one_per_line))
                    Spacer(Modifier.height(16.dp))
                    MealMateTextField(
                        value = state.steps,
                        onValueChange = onStepsChange,
                        label = stringResource(R.string.label_steps),
                        placeholder = stringResource(R.string.hint_steps),
                        errorText = state.stepsError?.let { stringResource(it) },
                        singleLine = false,
                        minLines = 5,
                        imeAction = ImeAction.Default,
                    )
                    HelperText(stringResource(R.string.helper_one_per_line))
                    Spacer(Modifier.height(16.dp))
                    MealMateTextField(
                        value = state.cost,
                        onValueChange = onCostChange,
                        label = stringResource(R.string.label_estimated_cost),
                        placeholder = stringResource(R.string.hint_estimated_cost),
                        errorText = state.costError?.let { stringResource(it) },
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.label_mood),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RecipeMoods.all.forEach { mood ->
                            FilterChip(
                                selected = state.mood == mood,
                                onClick = { onMoodSelect(mood) },
                                label = { Text(mood) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                            )
                        }
                    }
                    state.moodError?.let {
                        Text(
                            text = stringResource(it),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                        )
                    }

                    Spacer(Modifier.height(24.dp))
                    state.saveError?.let {
                        FormErrorBanner(message = stringResource(it))
                        Spacer(Modifier.height(12.dp))
                    }
                    PrimaryOutlinedButton(
                        text = stringResource(if (state.isEditing) R.string.action_save_changes else R.string.action_add_recipe),
                        onClick = onSave,
                        isLoading = state.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
private fun HelperText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp),
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun RecipeEditorPreview() {
    MealMateTheme(darkTheme = false) {
        RecipeEditorContent(
            state = RecipeEditorUiState(title = "Chicken Adobo", mood = "Comfort", cost = "250", submitAttempted = true),
            onBack = {}, onTitleChange = {}, onIngredientsChange = {}, onStepsChange = {},
            onCostChange = {}, onMoodSelect = {}, onSave = {}, onRetryLoad = {},
        )
    }
}
