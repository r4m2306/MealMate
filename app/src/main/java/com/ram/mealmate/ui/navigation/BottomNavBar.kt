package com.ram.mealmate.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.ram.mealmate.R
import com.ram.mealmate.ui.theme.Charcoal
import com.ram.mealmate.ui.theme.MealMateTheme
import com.ram.mealmate.ui.theme.SageGreen
import com.ram.mealmate.ui.theme.cardSurfaceColor

/** The five main tabs, in bar order. [route] is the destination's route pattern in the nav graph. */
enum class BottomTab(val route: String, @get:StringRes val label: Int, val icon: ImageVector) {
    Home(Routes.HOME, R.string.tab_home, Icons.Outlined.Home),
    Recipes(Routes.RECIPES, R.string.tab_recipes, Icons.AutoMirrored.Outlined.ListAlt),
    FoodCast(Routes.FOODCAST, R.string.tab_foodcast, Icons.Outlined.PhotoCamera),
    MealTracker(Routes.MEAL_TRACKER, R.string.tab_meal_tracker, Icons.Outlined.Watch),
    Profile(Routes.PROFILE, R.string.tab_profile, Icons.Outlined.AccountCircle);

    companion object {
        /** The tab showing [route], or null when it isn't one of the main tabs. */
        fun fromRoute(route: String?): BottomTab? = entries.find { it.route == route }
    }
}

private val BarHeight = 72.dp
private val CircleSize = 48.dp

/** How far the selected circle rises above the bar's top edge. */
private val CircleOverhang = 14.dp

/** Space the bar covers at the bottom of the screen, including the system navigation bar. */
@Composable
fun bottomNavBarHeight(): Dp =
    BarHeight + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

/**
 * White bar with rounded top corners. The selected tab rises into a sage-green circle with its
 * label below; the other tabs show only their icon.
 */
@Composable
fun BottomNavBar(
    selectedTab: BottomTab,
    onTabClick: (BottomTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(bottomNavBarHeight()),
    ) {
        // The surface is a separate layer because it clips, which would cut off the raised circle.
        Surface(
            modifier = Modifier.matchParentSize(),
            color = cardSurfaceColor(),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            shadowElevation = 12.dp,
        ) {}
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(BarHeight)
                .padding(horizontal = 4.dp)
                .selectableGroup(),
        ) {
            BottomTab.entries.forEach { tab ->
                BottomNavItem(
                    tab = tab,
                    selected = tab == selectedTab,
                    onClick = { onTabClick(tab) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    tab: BottomTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(tab.label)
    // One value drives the rise, circle, tint and label, so they always move together.
    val progress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow),
        label = "tabSelection",
    )
    // The spring overshoots slightly; that's only wanted for movement.
    val fraction = progress.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxHeight()
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 36.dp),
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics { contentDescription = label },
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset {
                    IntOffset(0, lerp((BarHeight - CircleSize) / 2, -CircleOverhang, progress).roundToPx())
                }
                .size(CircleSize),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        scaleX = fraction
                        scaleY = fraction
                        alpha = fraction
                        shadowElevation = 6.dp.toPx() * fraction
                        shape = CircleShape
                    }
                    .background(SageGreen, CircleShape),
            )
            Icon(
                imageVector = tab.icon,
                contentDescription = null,
                tint = lerp(MaterialTheme.colorScheme.onSurfaceVariant, Charcoal, fraction),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
            // Neighbours have no label, so long or enlarged text may spread past this tab's width.
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = CircleSize - CircleOverhang + 8.dp)
                .wrapContentWidth(unbounded = true)
                .graphicsLayer { alpha = fraction }
                .clearAndSetSemantics {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF2F3F2)
@Composable
private fun BottomNavBarPreview() {
    MealMateTheme(darkTheme = false) {
        BottomNavBar(selectedTab = BottomTab.Home, onTabClick = {}, modifier = Modifier.padding(top = 24.dp))
    }
}

@Preview(name = "Bottom bar – Meal Tracker, dark", showBackground = true, backgroundColor = 0xFF181A18)
@Composable
private fun BottomNavBarDarkPreview() {
    MealMateTheme(darkTheme = true) {
        BottomNavBar(selectedTab = BottomTab.MealTracker, onTabClick = {}, modifier = Modifier.padding(top = 24.dp))
    }
}
