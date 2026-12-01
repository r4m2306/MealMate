package com.ram.mealmate.ui.tracker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ram.mealmate.R
import com.ram.mealmate.domain.BudgetPeriod
import com.ram.mealmate.domain.MealBudget
import com.ram.mealmate.domain.MealType
import com.ram.mealmate.ui.components.CompactFilledButton
import com.ram.mealmate.ui.components.FormErrorBanner
import com.ram.mealmate.ui.components.MealMateTextField
import com.ram.mealmate.ui.theme.accentTextColor
import com.ram.mealmate.ui.theme.cardSurfaceColor
import com.ram.mealmate.ui.util.formatPeso

/** Bottom sheet for adding a meal, or editing [MealForm.editing]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MealSheet(
    form: MealForm,
    onFormChange: ((MealForm) -> MealForm) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cardSurfaceColor(),
    ) {
        Column(
            modifier = Modifier
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(
                    if (form.editing == null) R.string.tracker_add_meal else R.string.tracker_edit_meal
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            MealMateTextField(
                value = form.name,
                onValueChange = { value -> onFormChange { it.copy(name = value) } },
                label = stringResource(R.string.tracker_meal_name),
                errorText = form.nameError?.let { stringResource(it) },
            )
            Column {
                Text(
                    text = stringResource(R.string.tracker_meal_type),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MealType.entries.forEach { type ->
                        FilterChip(
                            selected = type == form.type,
                            onClick = { onFormChange { it.copy(type = type) } },
                            label = { Text(stringResource(type.label)) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MealMateTextField(
                    value = form.cost,
                    onValueChange = { value -> onFormChange { it.copy(cost = value) } },
                    label = stringResource(R.string.tracker_cost),
                    errorText = form.costError?.let { stringResource(it) },
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f),
                )
                MealMateTextField(
                    value = form.calories,
                    onValueChange = { value -> onFormChange { it.copy(calories = value) } },
                    label = stringResource(R.string.tracker_calories),
                    errorText = form.caloriesError?.let { stringResource(it) },
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = { onSave() }),
                    modifier = Modifier.weight(1f),
                )
            }
            if (form.saveError != null) FormErrorBanner(stringResource(form.saveError))
            CompactFilledButton(
                text = stringResource(R.string.action_save),
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Changes the selected period's budget. */
@Composable
internal fun BudgetDialog(budget: MealBudget, onSave: (Double) -> Unit, onDismiss: () -> Unit) {
    val initial = formatAmountInput(budget.amount)
    var text by rememberSaveable { mutableStateOf(initial) }
    var attempted by rememberSaveable { mutableStateOf(false) }
    val error = MealValidator.budget(text)
    val save = {
        attempted = true
        val amount = MealValidator.parseAmount(text)
        when {
            error != null || amount == null -> Unit
            // The shown daily amount is rounded: saving it untouched would nudge the weekly budget.
            text == initial -> onDismiss()
            else -> onSave(amount)
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cardSurfaceColor(),
        title = { Text(stringResource(R.string.tracker_edit_budget)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MealMateTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = stringResource(
                        when (budget.period) {
                            BudgetPeriod.Daily -> R.string.tracker_daily_budget
                            BudgetPeriod.Weekly -> R.string.tracker_weekly_budget
                        }
                    ),
                    errorText = if (attempted && error != null) stringResource(error) else null,
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = { save() }),
                )
                val amount = MealValidator.parseAmount(text)
                if (amount != null && error == null) {
                    val changed = budget.withAmount(amount)
                    Text(
                        text = when (budget.period) {
                            BudgetPeriod.Daily -> stringResource(R.string.tracker_per_week, formatPeso(changed.weekly))
                            BudgetPeriod.Weekly -> stringResource(R.string.tracker_per_day, formatPeso(changed.daily))
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = save) { Text(stringResource(R.string.action_save), color = accentTextColor()) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel), color = accentTextColor()) }
        },
    )
}
