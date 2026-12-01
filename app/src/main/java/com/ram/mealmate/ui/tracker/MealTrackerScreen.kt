package com.ram.mealmate.ui.tracker

import androidx.annotation.StringRes
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ram.mealmate.R
import com.ram.mealmate.data.FakeMealTrackerRepository
import com.ram.mealmate.domain.BudgetPeriod
import com.ram.mealmate.domain.DietLabel
import com.ram.mealmate.domain.DietScore
import com.ram.mealmate.domain.MealBudget
import com.ram.mealmate.domain.MealEntry
import com.ram.mealmate.domain.MealTrackerOverview
import com.ram.mealmate.domain.MealType
import com.ram.mealmate.ui.components.FormErrorBanner
import com.ram.mealmate.ui.components.MealMateCard
import com.ram.mealmate.ui.theme.BudgetOrangeDark
import com.ram.mealmate.ui.theme.BudgetOrangeLight
import com.ram.mealmate.ui.theme.BudgetRedDark
import com.ram.mealmate.ui.theme.BudgetRedLight
import com.ram.mealmate.ui.theme.Charcoal
import com.ram.mealmate.ui.theme.MealMateTheme
import com.ram.mealmate.ui.theme.SageGreen
import com.ram.mealmate.ui.theme.accentTextColor
import com.ram.mealmate.ui.theme.isLightTheme
import com.ram.mealmate.ui.theme.pageBackgroundColor
import com.ram.mealmate.ui.util.formatPeso
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.emptyFlow
import java.time.LocalDate

/** Room below the last item, so the floating button never covers it. */
private val FabClearance = 88.dp

/**
 * Budget, diet score, today's meals and weekly spending (Meal Tracker tab).
 *
 * @param bottomBar reserves the space covered by the app's bottom navigation bar.
 * @param scrollToTop emits when the already-selected Meal Tracker tab is tapped again.
 */
@Composable
fun MealTrackerScreen(
    bottomBar: @Composable () -> Unit = {},
    scrollToTop: Flow<Unit> = emptyFlow(),
    viewModel: MealTrackerViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    LaunchedEffect(scrollToTop) {
        scrollToTop.collect { listState.animateScrollToItem(0) }
    }
    LaunchedEffect(viewModel) {
        // Latest: deleting another meal replaces the snackbar instead of queueing behind it.
        viewModel.deleted.collectLatest { meal ->
            val result = snackbarHostState.showSnackbar(
                message = context.getString(R.string.tracker_deleted, meal.name),
                actionLabel = context.getString(R.string.tracker_undo),
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) viewModel.onUndoDelete(meal)
        }
    }
    MealTrackerContent(
        state = state,
        onPeriodChange = viewModel::onPeriodChange,
        onBudgetChange = viewModel::onBudgetChange,
        onAddClick = viewModel::onAddClick,
        onMealClick = viewModel::onMealClick,
        onDelete = { viewModel.onDelete(it) },
        bottomBar = bottomBar,
        listState = listState,
        snackbarHostState = snackbarHostState,
    )
    state.form?.let { form ->
        MealSheet(
            form = form,
            onFormChange = { viewModel.onFormChange(it) },
            onSave = viewModel::onSave,
            onDismiss = { viewModel.onDismissForm() },
        )
    }
}

@Composable
fun MealTrackerContent(
    state: MealTrackerUiState,
    onPeriodChange: (BudgetPeriod) -> Unit,
    onBudgetChange: (Double) -> Unit,
    onAddClick: () -> Unit,
    onMealClick: (MealEntry) -> Unit,
    onDelete: (MealEntry) -> Unit,
    bottomBar: @Composable () -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    var editingBudget by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        containerColor = pageBackgroundColor(),
        contentColor = MaterialTheme.colorScheme.onBackground,
        bottomBar = bottomBar,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                // The button hides its text from screen readers, so the icon carries the label.
                icon = { Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.tracker_add_meal)) },
                text = { Text(stringResource(R.string.tracker_add_meal)) },
                containerColor = SageGreen,
                contentColor = Charcoal,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = innerPadding.calculateBottomPadding() + FabClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.error != null) {
                item(key = "error") { FormErrorBanner(stringResource(state.error)) }
            }
            val overview = state.overview ?: return@LazyColumn
            item(key = "budget") {
                BudgetCard(overview, onPeriodChange = onPeriodChange, onEdit = { editingBudget = true })
            }
            item(key = "score") { DietScoreCard(overview.dietScore) }
            item(key = "today") { CardTitle(stringResource(R.string.tracker_today)) }
            if (overview.todayMeals.isEmpty()) {
                item(key = "empty") { NoMeals() }
            }
            MealType.entries.forEach { type ->
                val meals = overview.todayMeals.filter { it.type == type }
                if (meals.isNotEmpty()) {
                    item(key = type.name) { GroupHeader(type, meals.sumOf { it.cost }) }
                    items(meals, key = { it.id }) { meal ->
                        MealRow(
                            meal = meal,
                            onClick = { onMealClick(meal) },
                            onDelete = { onDelete(meal) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
            item(key = "week") { WeeklyOverviewCard(overview) }
        }
    }
    val budget = state.overview?.budget
    if (editingBudget && budget != null) {
        BudgetDialog(
            budget = budget,
            onSave = {
                onBudgetChange(it)
                editingBudget = false
            },
            onDismiss = { editingBudget = false },
        )
    }
}

// --- Budget ---

/** How close the budget is to running out. Change the thresholds in [of]. */
private enum class BudgetStatus(val icon: ImageVector) {
    OnTrack(Icons.Outlined.CheckCircle),
    RunningLow(Icons.Outlined.WarningAmber),
    AlmostGone(Icons.Outlined.ErrorOutline),
    Over(Icons.Outlined.ErrorOutline);

    companion object {
        fun of(spent: Double, budget: Double): BudgetStatus = when {
            spent > budget -> Over
            spent >= budget * 0.9 -> AlmostGone
            spent >= budget * 0.7 -> RunningLow
            else -> OnTrack
        }
    }
}

@Composable
private fun BudgetStatus.color(): Color = when (this) {
    BudgetStatus.OnTrack -> accentTextColor()
    BudgetStatus.RunningLow -> if (isLightTheme()) BudgetOrangeLight else BudgetOrangeDark
    BudgetStatus.AlmostGone, BudgetStatus.Over -> if (isLightTheme()) BudgetRedLight else BudgetRedDark
}

@Composable
private fun BudgetCard(overview: MealTrackerOverview, onPeriodChange: (BudgetPeriod) -> Unit, onEdit: () -> Unit) {
    val budget = overview.budget
    val left = overview.budgetLeft
    val status = BudgetStatus.of(overview.spent, budget.amount)
    val statusColor = status.color()
    MealMateCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CardTitle(stringResource(R.string.tracker_budget), Modifier.weight(1f))
            IconButton(onClick = onEdit) {
                Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.tracker_edit_budget))
            }
        }
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            BudgetPeriod.entries.forEachIndexed { index, period ->
                SegmentedButton(
                    selected = period == budget.period,
                    onClick = { onPeriodChange(period) },
                    shape = SegmentedButtonDefaults.itemShape(index, BudgetPeriod.entries.size),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                ) {
                    Text(
                        stringResource(
                            when (period) {
                                BudgetPeriod.Daily -> R.string.tracker_daily
                                BudgetPeriod.Weekly -> R.string.tracker_weekly
                            }
                        )
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Figure(stringResource(R.string.tracker_budget), formatPeso(budget.amount), Modifier.weight(1f))
            Figure(stringResource(R.string.tracker_spent), formatPeso(overview.spent), Modifier.weight(1f))
            Figure(
                stringResource(R.string.tracker_left),
                formatPeso(left.coerceAtLeast(0.0)),
                Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { (overview.spent / budget.amount).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color = statusColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
        Spacer(Modifier.height(8.dp))
        // Icon and words as well, so the state never depends on telling the colors apart.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(status.icon, contentDescription = null, tint = statusColor, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = when (status) {
                    BudgetStatus.OnTrack -> stringResource(R.string.tracker_on_track)
                    BudgetStatus.RunningLow -> stringResource(R.string.tracker_running_low)
                    BudgetStatus.AlmostGone -> stringResource(R.string.tracker_almost_gone)
                    BudgetStatus.Over -> stringResource(R.string.tracker_over_by, formatPeso(-left))
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

// --- Diet score ---

@get:StringRes
internal val DietLabel.label: Int
    get() = when (this) {
        DietLabel.Excellent -> R.string.diet_excellent
        DietLabel.Good -> R.string.diet_good
        DietLabel.Fair -> R.string.diet_fair
        DietLabel.Poor -> R.string.diet_poor
    }

@Composable
private fun DietScoreCard(score: DietScore?) {
    MealMateCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                CardTitle(stringResource(R.string.tracker_diet_score))
                Text(
                    text = stringResource(score?.label?.label ?: R.string.tracker_no_score),
                    style = MaterialTheme.typography.bodyMedium,
                    color = accentTextColor(),
                )
            }
            Text(
                text = stringResource(R.string.tracker_score_of_100, score?.points?.toString() ?: "—"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

// --- Today's meals ---

@get:StringRes
internal val MealType.label: Int
    get() = when (this) {
        MealType.Breakfast -> R.string.category_breakfast
        MealType.Lunch -> R.string.category_lunch
        MealType.Dinner -> R.string.category_dinner
        MealType.Snack -> R.string.tracker_snacks
    }

@Composable
private fun NoMeals() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            Icons.Outlined.Restaurant,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.tracker_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun GroupHeader(type: MealType, total: Double) {
    Row {
        Text(
            text = stringResource(type.label),
            style = MaterialTheme.typography.titleSmall,
            color = accentTextColor(),
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        Text(
            text = formatPeso(total),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MealRow(meal: MealEntry, onClick: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    // Not rememberSwipeToDismissBoxState: that one is saved per list key, so a meal brought back by
    // Undo would come back already swiped away.
    val threshold = SwipeToDismissBoxDefaults.positionalThreshold
    val swipeState = remember { SwipeToDismissBoxState(SwipeToDismissBoxValue.Settled, threshold) }
    val deleteLabel = stringResource(R.string.action_delete)
    SwipeToDismissBox(
        state = swipeState,
        onDismiss = { onDelete() },
        modifier = modifier,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(16.dp))
                    .padding(horizontal = 20.dp),
                contentAlignment = if (swipeState.dismissDirection == SwipeToDismissBoxValue.StartToEnd) {
                    Alignment.CenterStart
                } else {
                    Alignment.CenterEnd
                },
            ) {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
    ) {
        MealMateCard(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    // Swiping isn't possible with TalkBack.
                    customActions = listOf(
                        CustomAccessibilityAction(deleteLabel) {
                            onDelete()
                            true
                        }
                    )
                },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = meal.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (meal.calories != null) {
                        Text(
                            text = stringResource(R.string.tracker_kcal, meal.calories),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Text(text = formatPeso(meal.cost), style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

// --- Shared pieces ---

@Composable
internal fun CardTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = modifier.semantics { heading() },
    )
}

/** Small label over a number. */
@Composable
internal fun Figure(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

private val previewOverview = LocalDate.of(2026, 12, 1).let { today ->
    MealTrackerOverview(today, FakeMealTrackerRepository.sampleMeals(today), MealBudget())
}

@Preview(name = "Meal tracker – empty day", showBackground = true, showSystemUi = true)
@Composable
private fun MealTrackerEmptyPreview() {
    MealMateTheme(darkTheme = false) {
        MealTrackerContent(MealTrackerUiState(previewOverview), {}, {}, {}, {}, {})
    }
}

@Preview(name = "Meal tracker – dark", showBackground = true, showSystemUi = true)
@Composable
private fun MealTrackerDarkPreview() {
    // Yesterday's samples shown as today's meals.
    val today = previewOverview.today.minusDays(1)
    MealMateTheme(darkTheme = true) {
        MealTrackerContent(MealTrackerUiState(previewOverview.copy(today = today)), {}, {}, {}, {}, {})
    }
}
