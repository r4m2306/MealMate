package com.ram.mealmate.ui.profile

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ram.mealmate.R
import com.ram.mealmate.domain.DietaryPreference
import com.ram.mealmate.domain.ThemeMode
import com.ram.mealmate.ui.components.FormErrorBanner
import com.ram.mealmate.ui.components.MealMateTextField
import com.ram.mealmate.ui.theme.MealMateTheme
import com.ram.mealmate.ui.theme.accentTextColor
import com.ram.mealmate.ui.theme.cardSurfaceColor

@get:StringRes
internal val DietaryPreference.label: Int
    get() = when (this) {
        DietaryPreference.Vegetarian -> R.string.diet_vegetarian
        DietaryPreference.Vegan -> R.string.diet_vegan
        DietaryPreference.Halal -> R.string.diet_halal
        DietaryPreference.NoPork -> R.string.diet_no_pork
        DietaryPreference.LowSugar -> R.string.diet_low_sugar
        DietaryPreference.LowCarb -> R.string.diet_low_carb
        DietaryPreference.DairyFree -> R.string.diet_dairy_free
    }

@Composable
internal fun EditProfileDialog(
    form: NameForm,
    onNameChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cardSurfaceColor(),
        title = { Text(stringResource(R.string.profile_edit)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MealMateTextField(
                    value = form.name,
                    onValueChange = onNameChange,
                    label = stringResource(R.string.profile_name),
                    errorText = if (form.showNameError) stringResource(R.string.profile_name_error) else null,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = { onSave() }),
                )
                if (form.saveError != null) FormErrorBanner(stringResource(form.saveError))
            }
        },
        confirmButton = { DialogButton(stringResource(R.string.action_save), onSave, enabled = !form.isSaving) },
        dismissButton = { DialogButton(stringResource(R.string.action_cancel), onDismiss, enabled = !form.isSaving) },
    )
}

/** Choices only apply on Save, so Cancel leaves them as they were. */
@Composable
internal fun DietaryPreferencesDialog(
    selected: Set<DietaryPreference>,
    onSave: (Set<DietaryPreference>) -> Unit,
    onDismiss: () -> Unit,
) {
    // An ArrayList, because that's what can be saved across rotation.
    var choices by rememberSaveable { mutableStateOf(ArrayList(selected)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cardSurfaceColor(),
        title = { Text(stringResource(R.string.profile_diet)) },
        text = {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                DietaryPreference.entries.forEach { preference ->
                    val isSelected = preference in choices
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            choices = ArrayList(if (isSelected) choices - preference else choices + preference)
                        },
                        label = { Text(stringResource(preference.label)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }
        },
        confirmButton = { DialogButton(stringResource(R.string.action_save), { onSave(choices.toSet()) }) },
        dismissButton = { DialogButton(stringResource(R.string.action_cancel), onDismiss) },
    )
}

@get:StringRes
internal val ThemeMode.label: Int
    get() = when (this) {
        ThemeMode.System -> R.string.theme_system
        ThemeMode.Light -> R.string.theme_light
        ThemeMode.Dark -> R.string.theme_dark
    }

/** Picking an option applies it right away. */
@Composable
internal fun ThemeDialog(selected: ThemeMode, onSelect: (ThemeMode) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cardSurfaceColor(),
        title = { Text(stringResource(R.string.profile_theme)) },
        text = {
            Column(Modifier.selectableGroup()) {
                ThemeMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = mode == selected,
                                role = Role.RadioButton,
                                onClick = { onSelect(mode) },
                            )
                            .heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = mode == selected,
                            onClick = null, // handled by the row
                            colors = RadioButtonDefaults.colors(selectedColor = accentTextColor()),
                        )
                        Text(
                            text = stringResource(mode.label),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 12.dp),
                        )
                    }
                }
            }
        },
        confirmButton = { DialogButton(stringResource(R.string.action_cancel), onDismiss) },
    )
}

@Preview
@Composable
private fun ThemePreview() {
    MealMateTheme(darkTheme = false) { ThemeDialog(ThemeMode.System, {}, {}) }
}

@Composable
internal fun AboutDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cardSurfaceColor(),
        title = { Text(stringResource(R.string.profile_about)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.profile_about_body))
                Text(stringResource(R.string.profile_version, appVersion()))
            }
        },
        confirmButton = { DialogButton(stringResource(R.string.action_ok), onDismiss) },
    )
}

/** Version name from the app's build file. */
@Composable
internal fun appVersion(): String {
    val context = LocalContext.current
    // Previews have no installed package to ask.
    return runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
        .getOrNull() ?: "—"
}

@Composable
private fun DialogButton(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    TextButton(onClick = onClick, enabled = enabled) {
        Text(text, color = accentTextColor().copy(alpha = if (enabled) 1f else 0.4f))
    }
}

@Preview
@Composable
private fun EditProfilePreview() {
    MealMateTheme(darkTheme = false) { EditProfileDialog(NameForm("", submitAttempted = true), {}, {}, {}) }
}

@Preview
@Composable
private fun DietaryPreferencesPreview() {
    MealMateTheme(darkTheme = false) {
        DietaryPreferencesDialog(setOf(DietaryPreference.Halal, DietaryPreference.LowSugar), {}, {})
    }
}
