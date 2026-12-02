package com.ram.mealmate.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ram.mealmate.R
import com.ram.mealmate.data.FakeFoodCastRepository
import com.ram.mealmate.data.FakeHomeRepository
import com.ram.mealmate.domain.FoodItem
import com.ram.mealmate.domain.LiveStream
import com.ram.mealmate.domain.MealSummary
import com.ram.mealmate.ui.components.CompactOutlinedButton
import com.ram.mealmate.ui.components.FormErrorBanner
import com.ram.mealmate.ui.components.AssetThumbnail
import com.ram.mealmate.ui.components.ImageOrPlaceholder
import com.ram.mealmate.ui.components.recipeThumbnailAsset
import com.ram.mealmate.ui.components.LiveBadge
import com.ram.mealmate.ui.components.MealMateCard
import com.ram.mealmate.ui.components.MealMateSearchBar
import com.ram.mealmate.ui.theme.LiveRed
import com.ram.mealmate.ui.theme.MealMateTheme
import com.ram.mealmate.ui.theme.StarAmber
import com.ram.mealmate.ui.theme.accentTextColor
import com.ram.mealmate.ui.theme.cardSurfaceColor
import com.ram.mealmate.ui.theme.pageBackgroundColor
import com.ram.mealmate.ui.tracker.label
import com.ram.mealmate.ui.util.formatPeso
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

private val ScreenPadding = 16.dp
private val FoodCardWidth = 156.dp
private const val MAX_STARS = 5

/**
 * Home dashboard.
 *
 * @param bottomBar reserves the space covered by the app's bottom navigation bar.
 * @param scrollToTop emits when the already-selected Home tab is tapped again.
 */
@Composable
fun HomeScreen(
    onNotificationsClick: () -> Unit,
    onCookAtHomeClick: () -> Unit,
    onCreateClick: () -> Unit,
    onMealTrackerClick: () -> Unit,
    onFoodClick: (String) -> Unit,
    onFoodCastClick: () -> Unit,
    onStreamClick: (String) -> Unit,
    bottomBar: @Composable () -> Unit = {},
    scrollToTop: Flow<Unit> = emptyFlow(),
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    LaunchedEffect(scrollToTop) {
        scrollToTop.collect { listState.animateScrollToItem(0) }
    }
    HomeContent(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onNotificationsClick = {
            viewModel.onNotificationsOpened()
            onNotificationsClick()
        },
        onCookAtHomeClick = onCookAtHomeClick,
        onCreateClick = onCreateClick,
        onMealTrackerClick = onMealTrackerClick,
        onFoodClick = onFoodClick,
        onFoodCastClick = onFoodCastClick,
        onStreamClick = onStreamClick,
        bottomBar = bottomBar,
        listState = listState,
    )
}

@Composable
fun HomeContent(
    state: HomeUiState,
    onQueryChange: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onCookAtHomeClick: () -> Unit,
    onCreateClick: () -> Unit,
    onMealTrackerClick: () -> Unit,
    onFoodClick: (String) -> Unit,
    onFoodCastClick: () -> Unit,
    onStreamClick: (String) -> Unit,
    bottomBar: @Composable () -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
) {
    Scaffold(
        containerColor = pageBackgroundColor(),
        contentColor = MaterialTheme.colorScheme.onBackground,
        bottomBar = bottomBar,
    ) { innerPadding ->
        val itemModifier = Modifier.padding(horizontal = ScreenPadding)
        // The bottom inset is content padding, so the list scrolls behind the bar's rounded corners
        // but its last item still stops above the bar.
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .imePadding(),
            contentPadding = PaddingValues(top = 12.dp, bottom = innerPadding.calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") {
                HomeHeader(
                    userName = state.userName ?: stringResource(R.string.home_name_fallback),
                    hasUnread = state.hasUnreadNotifications,
                    onNotificationsClick = onNotificationsClick,
                    modifier = itemModifier,
                )
            }
            item(key = "search") {
                MealMateSearchBar(
                    query = state.query,
                    onQueryChange = onQueryChange,
                    placeholder = stringResource(R.string.home_search_hint),
                    modifier = itemModifier,
                )
            }
            if (state.loadError != null) {
                item(key = "error") {
                    FormErrorBanner(message = stringResource(state.loadError), modifier = itemModifier)
                }
            }
            item(key = "assistant") {
                AssistantCard(
                    onCookAtHomeClick = onCookAtHomeClick,
                    onCreateClick = onCreateClick,
                    modifier = itemModifier,
                )
            }
            item(key = "tracker") {
                MealTrackerCard(summary = state.mealSummary, onClick = onMealTrackerClick, modifier = itemModifier)
            }
            item(key = "foods") {
                FoodsSection(foods = state.visibleFoods, onFoodClick = onFoodClick)
            }
            item(key = "foodcast") {
                FoodCastCard(
                    streams = state.liveStreams,
                    onClick = onFoodCastClick,
                    onStreamClick = onStreamClick,
                    modifier = itemModifier,
                )
            }
        }
    }
}

// --- Header & search ---

@Composable
private fun HomeHeader(
    userName: String,
    hasUnread: Boolean,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.home_tagline),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = userName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(12.dp))
        NotificationBell(hasUnread = hasUnread, onClick = onNotificationsClick)
    }
}

@Composable
private fun NotificationBell(hasUnread: Boolean, onClick: () -> Unit) {
    val description = stringResource(
        if (hasUnread) R.string.cd_notifications_unread else R.string.cd_notifications
    )
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = cardSurfaceColor(),
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 2.dp,
        modifier = Modifier.size(48.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box {
                Icon(Icons.Outlined.NotificationsNone, contentDescription = description)
                if (hasUnread) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .size(10.dp)
                            .border(1.5.dp, cardSurfaceColor(), CircleShape)
                            .padding(1.dp)
                            .background(LiveRed, CircleShape)
                    )
                }
            }
        }
    }
}

// --- AI Assistant ---

@Composable
private fun AssistantCard(
    onCookAtHomeClick: () -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MealMateCard(modifier = modifier) {
        CardHeader(
            icon = Icons.Outlined.SmartToy,
            title = stringResource(R.string.home_ai_title),
            subtitle = stringResource(R.string.home_ai_subtitle),
        )
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CompactOutlinedButton(
                text = stringResource(R.string.home_cook_at_home),
                onClick = onCookAtHomeClick,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.home_or),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp),
            )
            CompactOutlinedButton(
                text = stringResource(R.string.home_create),
                onClick = onCreateClick,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

// --- Meal tracker ---

@Composable
private fun MealTrackerCard(summary: MealSummary?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    MealMateCard(modifier = modifier, onClick = onClick) {
        CardHeader(
            icon = Icons.AutoMirrored.Outlined.Assignment,
            title = stringResource(R.string.home_tracker_title),
        )
        Spacer(Modifier.height(12.dp))
        // Dashes keep the card the same height until the numbers load.
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.home_budget_left, summary?.let { formatPeso(it.budgetLeft) } ?: "—"),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.home_diet_score, summary?.dietScore?.let { stringResource(it.label.label) } ?: "—"),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = accentTextColor(),
                textAlign = TextAlign.End,
            )
        }
    }
}

// --- Foods you might like ---

@Composable
private fun FoodsSection(foods: List<FoodItem>?, onFoodClick: (String) -> Unit) {
    Column {
        Text(
            text = stringResource(R.string.home_foods_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = ScreenPadding),
        )
        Spacer(Modifier.height(12.dp))
        // A shared minimum height stops the page jumping when a search has no matches.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 212.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            when {
                foods == null -> Unit
                foods.isEmpty() -> NoFoodsFound(Modifier.align(Alignment.Center))
                else -> LazyRow(
                    // Vertical padding keeps the card shadows from being clipped.
                    contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(foods, key = { it.id }) { food ->
                        FoodCard(food = food, onClick = { onFoodClick(food.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun NoFoodsFound(modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = Icons.Outlined.SearchOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.home_foods_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FoodCard(food: FoodItem, onClick: () -> Unit) {
    MealMateCard(modifier = Modifier.width(FoodCardWidth), onClick = onClick, contentPadding = 10.dp) {
        AssetThumbnail(
            assetPath = recipeThumbnailAsset(food.id),
            placeholderIcon = Icons.Outlined.Restaurant,
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = food.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        StarRating(food.rating)
        Text(
            text = pluralStringResource(R.plurals.review_count, food.reviewCount, food.reviewCount),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StarRating(rating: Int) {
    val description = stringResource(R.string.cd_star_rating, rating)
    Row(Modifier.clearAndSetSemantics { contentDescription = description }) {
        repeat(MAX_STARS) { index ->
            Icon(
                imageVector = if (index < rating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                contentDescription = null,
                tint = StarAmber,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

// --- FoodCast ---

@Composable
private fun FoodCastCard(
    streams: List<LiveStream>,
    onClick: () -> Unit,
    onStreamClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    MealMateCard(modifier = modifier, onClick = onClick) {
        CardHeader(
            icon = Icons.Outlined.Videocam,
            title = stringResource(R.string.home_foodcast_title),
            subtitle = stringResource(R.string.home_foodcast_subtitle),
        )
        if (streams.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(streams, key = { it.id }) { stream ->
                    LiveThumbnail(stream = stream, onClick = { onStreamClick(stream.id) })
                }
            }
        }
    }
}

@Composable
private fun LiveThumbnail(stream: LiveStream, onClick: () -> Unit) {
    Box(
        Modifier
            .size(width = 132.dp, height = 88.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClickLabel = stream.title, onClick = onClick),
    ) {
        ImageOrPlaceholder(
            imageRes = stream.imageRes,
            placeholderIcon = Icons.Outlined.Videocam,
            modifier = Modifier.fillMaxSize(),
        )
        LiveBadge(
            Modifier
                .align(Alignment.TopStart)
                .padding(6.dp),
        )
    }
}

// --- Shared pieces ---

/** Icon in a soft green tile + title + optional subtitle. */
@Composable
private fun CardHeader(icon: ImageVector, title: String, subtitle: String? = null) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private val previewState = HomeUiState(
    userName = "Ram",
    hasUnreadNotifications = true,
    foods = FakeHomeRepository.SAMPLE_FOODS,
    liveStreams = FakeFoodCastRepository.SAMPLE_STREAMS,
    mealSummary = FakeHomeRepository.SAMPLE_SUMMARY,
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    MealMateTheme(darkTheme = false) {
        HomeContent(previewState, {}, {}, {}, {}, {}, {}, {}, {})
    }
}

@Preview(name = "Home – no results", showBackground = true, showSystemUi = true)
@Composable
private fun HomeNoResultsPreview() {
    MealMateTheme(darkTheme = false) {
        HomeContent(previewState.copy(query = "sushi"), {}, {}, {}, {}, {}, {}, {}, {})
    }
}

@Preview(name = "Home – dark", showBackground = true, showSystemUi = true)
@Composable
private fun HomeDarkPreview() {
    MealMateTheme(darkTheme = true) {
        HomeContent(previewState, {}, {}, {}, {}, {}, {}, {}, {})
    }
}
