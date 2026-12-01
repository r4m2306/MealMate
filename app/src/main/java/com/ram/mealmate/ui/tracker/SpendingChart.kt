package com.ram.mealmate.ui.tracker

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ram.mealmate.R
import com.ram.mealmate.domain.DaySpending
import com.ram.mealmate.domain.MealTrackerOverview
import com.ram.mealmate.ui.components.MealMateCard
import com.ram.mealmate.ui.theme.accentTextColor
import com.ram.mealmate.ui.util.formatPeso
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/** Spending per day for the last 7 days. Tapping a day shows its amount; today is shown first. */
@Composable
internal fun WeeklyOverviewCard(overview: MealTrackerOverview, modifier: Modifier = Modifier) {
    val days = overview.lastSevenDays
    val average = overview.averageDailySpend
    var selected by rememberSaveable { mutableIntStateOf(days.lastIndex) }
    MealMateCard(modifier = modifier.fillMaxWidth()) {
        CardTitle(stringResource(R.string.tracker_weekly_overview))
        Text(
            text = stringResource(R.string.tracker_last_7_days),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Row {
            Figure(
                label = formatDay(days[selected]),
                value = formatPeso(days[selected].amount),
                modifier = Modifier.weight(1f),
            )
            Figure(
                label = stringResource(R.string.tracker_average),
                value = formatPeso(average),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(16.dp))
        BarChart(days = days, average = average, selected = selected, onSelect = { selected = it })
    }
}

@Composable
private fun BarChart(days: List<DaySpending>, average: Double, selected: Int, onSelect: (Int) -> Unit) {
    val barColor = accentTextColor()
    val lineColor = MaterialTheme.colorScheme.onSurfaceVariant
    // Never zero, so an empty week draws flat instead of dividing by zero.
    val max = days.maxOf { it.amount }.coerceAtLeast(1.0)
    Box(
        Modifier
            .fillMaxWidth()
            .height(140.dp),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val slot = size.width / days.size
            val barWidth = minOf(24.dp.toPx(), slot * 0.6f)
            val radius = CornerRadius(4.dp.toPx())
            days.forEachIndexed { index, day ->
                val barHeight = (day.amount / max).toFloat() * size.height
                // Mirrored in right-to-left layouts, where the day labels are too.
                val position = if (layoutDirection.ordinal == 0) index else days.lastIndex - index
                val bar = RoundRect(
                    rect = Rect(
                        offset = Offset(slot * position + (slot - barWidth) / 2, size.height - barHeight),
                        size = Size(barWidth, barHeight),
                    ),
                    topLeft = radius,
                    topRight = radius,
                )
                if (barHeight > 0f) {
                    drawPath(Path().apply { addRoundRect(bar) }, barColor, alpha = if (index == selected) 1f else 0.5f)
                }
            }
            val averageY = size.height - (average / max).toFloat() * size.height
            drawLine(
                color = lineColor,
                start = Offset(0f, averageY),
                end = Offset(size.width, averageY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())),
            )
            drawLine(
                color = lineColor.copy(alpha = 0.4f),
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 1.dp.toPx(),
            )
        }
        // Invisible full-height targets: much easier to hit than the bars, and readable by TalkBack.
        Row(
            Modifier
                .fillMaxSize()
                .selectableGroup(),
        ) {
            days.forEachIndexed { index, day ->
                val description = "${formatDay(day)}, ${formatPeso(day.amount)}"
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(
                            selected = index == selected,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(index) },
                        )
                        .semantics { contentDescription = description },
                )
            }
        }
    }
    Spacer(Modifier.height(6.dp))
    Row(Modifier.clearAndSetSemantics {}) {
        days.forEachIndexed { index, day ->
            Text(
                text = day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (index == selected) FontWeight.Bold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(
        text = stringResource(R.string.tracker_average_line),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

private fun formatDay(day: DaySpending): String =
    day.date.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
