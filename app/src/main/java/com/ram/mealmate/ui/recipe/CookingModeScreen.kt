package com.ram.mealmate.ui.recipe

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ram.mealmate.R
import com.ram.mealmate.data.FakeRecipeCatalogRepository
import com.ram.mealmate.ui.components.CompactFilledButton
import com.ram.mealmate.ui.components.CompactOutlinedButton
import com.ram.mealmate.ui.theme.MealMateTheme
import com.ram.mealmate.ui.theme.SageGreen
import com.ram.mealmate.ui.theme.accentTextColor
import com.ram.mealmate.ui.theme.pageBackgroundColor

/** Full-screen, one-step-at-a-time cooking mode. */
@Composable
fun CookingModeScreen(
    onClose: () -> Unit,
    viewModel: CatalogDetailViewModel = viewModel(factory = CatalogDetailViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var step by rememberSaveable { mutableIntStateOf(0) }
    CookingModeContent(
        title = state.recipe?.name.orEmpty(),
        steps = state.recipe?.steps.orEmpty(),
        step = step,
        onStepChange = { step = it },
        onClose = onClose,
    )
}

@Composable
fun CookingModeContent(
    title: String,
    steps: List<String>,
    step: Int,
    onStepChange: (Int) -> Unit,
    onClose: () -> Unit,
) {
    Scaffold(
        containerColor = pageBackgroundColor(),
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onClose) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close_cooking))
                }
            }
            if (steps.isNotEmpty()) {
                val isLast = step >= steps.lastIndex
                val progress by animateFloatAsState((step + 1f) / steps.size, label = "cookingProgress")
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = SageGreen,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
                // Keyed by step, so each one starts scrolled to its top.
                key(step) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = stringResource(R.string.cooking_step_of, step + 1, steps.size),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = accentTextColor(),
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = steps[step.coerceIn(steps.indices)],
                                style = MaterialTheme.typography.headlineSmall,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CompactOutlinedButton(
                        text = stringResource(R.string.cooking_previous),
                        onClick = { onStepChange(step - 1) },
                        enabled = step > 0,
                        modifier = Modifier.weight(1f),
                    )
                    CompactFilledButton(
                        text = stringResource(if (isLast) R.string.cooking_finish else R.string.cooking_next),
                        onClick = { if (isLast) onClose() else onStepChange(step + 1) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CookingModePreview() {
    val recipe = FakeRecipeCatalogRepository.SAMPLE_RECIPES.first()
    MealMateTheme(darkTheme = false) { CookingModeContent(recipe.name, recipe.steps, 1, {}, {}) }
}
