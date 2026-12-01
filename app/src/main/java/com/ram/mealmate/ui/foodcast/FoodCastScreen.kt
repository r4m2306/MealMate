package com.ram.mealmate.ui.foodcast

import android.text.format.DateUtils
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ram.mealmate.R
import com.ram.mealmate.data.FakeFoodCastRepository
import com.ram.mealmate.domain.CommunityPost
import com.ram.mealmate.domain.LiveStream
import com.ram.mealmate.domain.StreamCategory
import com.ram.mealmate.domain.UpcomingStream
import com.ram.mealmate.ui.components.FormErrorBanner
import com.ram.mealmate.ui.components.ImageOrPlaceholder
import com.ram.mealmate.ui.components.LiveBadge
import com.ram.mealmate.ui.components.MealMateCard
import com.ram.mealmate.ui.components.UriImageOrPlaceholder
import com.ram.mealmate.ui.theme.Charcoal
import com.ram.mealmate.ui.theme.LiveRed
import com.ram.mealmate.ui.theme.MealMateTheme
import com.ram.mealmate.ui.theme.SageGreen
import com.ram.mealmate.ui.theme.accentTextColor
import com.ram.mealmate.ui.theme.pageBackgroundColor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val ScreenPadding = 16.dp

/** Room below the last item, so the floating button never covers it. */
private val FabClearance = 88.dp

/**
 * Livestreams and the community feed (FoodCast tab).
 *
 * @param bottomBar reserves the space covered by the app's bottom navigation bar.
 * @param scrollToTop emits when the already-selected FoodCast tab is tapped again.
 */
@Composable
fun FoodCastScreen(
    onStreamClick: (String) -> Unit,
    onCreateClick: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
    scrollToTop: Flow<Unit> = emptyFlow(),
    viewModel: FoodCastViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val liveListState = rememberLazyListState()
    val communityListState = rememberLazyListState()
    val currentTab by rememberUpdatedState(state.tab)
    LaunchedEffect(scrollToTop) {
        scrollToTop.collect {
            val list = if (currentTab == FoodCastTab.Live) liveListState else communityListState
            list.animateScrollToItem(0)
        }
    }
    LaunchedEffect(state.scrollToNewPost) {
        if (state.scrollToNewPost) {
            communityListState.scrollToItem(0)
            viewModel.onScrolledToNewPost()
        }
    }
    FoodCastContent(
        state = state,
        onTabChange = viewModel::onTabChange,
        onCategoryChange = viewModel::onCategoryChange,
        onToggleReminder = viewModel::onToggleReminder,
        onToggleLike = viewModel::onToggleLike,
        onRefresh = viewModel::onRefresh,
        onStreamClick = onStreamClick,
        onCreateClick = onCreateClick,
        bottomBar = bottomBar,
        liveListState = liveListState,
        communityListState = communityListState,
    )
}

@Composable
fun FoodCastContent(
    state: FoodCastUiState,
    onTabChange: (FoodCastTab) -> Unit,
    onCategoryChange: (StreamCategory?) -> Unit,
    onToggleReminder: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onRefresh: () -> Unit,
    onStreamClick: (String) -> Unit,
    onCreateClick: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
    liveListState: LazyListState = rememberLazyListState(),
    communityListState: LazyListState = rememberLazyListState(),
) {
    Scaffold(
        containerColor = pageBackgroundColor(),
        contentColor = MaterialTheme.colorScheme.onBackground,
        bottomBar = bottomBar,
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateClick, containerColor = SageGreen, contentColor = Charcoal) {
                Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.cd_create_post))
            }
        },
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            TabSelector(selected = state.tab, onSelect = onTabChange)
            if (state.loadError != null) {
                FormErrorBanner(
                    message = stringResource(state.loadError),
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp),
                )
            }
            val bottomPadding = innerPadding.calculateBottomPadding() + FabClearance
            when (state.tab) {
                FoodCastTab.Live -> LiveTab(
                    state = state,
                    onCategoryChange = onCategoryChange,
                    onToggleReminder = onToggleReminder,
                    onStreamClick = onStreamClick,
                    listState = liveListState,
                    contentPadding = PaddingValues(bottom = bottomPadding),
                )
                FoodCastTab.Community -> CommunityTab(
                    state = state,
                    onToggleLike = onToggleLike,
                    onRefresh = onRefresh,
                    listState = communityListState,
                    contentPadding = PaddingValues(
                        start = ScreenPadding,
                        end = ScreenPadding,
                        top = 8.dp,
                        bottom = bottomPadding,
                    ),
                )
            }
        }
    }
}

@get:StringRes
private val FoodCastTab.label: Int
    get() = when (this) {
        FoodCastTab.Live -> R.string.foodcast_tab_live
        FoodCastTab.Community -> R.string.foodcast_tab_community
    }

@Composable
private fun TabSelector(selected: FoodCastTab, onSelect: (FoodCastTab) -> Unit) {
    SingleChoiceSegmentedButtonRow(
        Modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
    ) {
        FoodCastTab.entries.forEachIndexed { index, tab ->
            SegmentedButton(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                shape = SegmentedButtonDefaults.itemShape(index, FoodCastTab.entries.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Text(stringResource(tab.label))
            }
        }
    }
}

// --- Live ---

@Composable
private fun LiveTab(
    state: FoodCastUiState,
    onCategoryChange: (StreamCategory?) -> Unit,
    onToggleReminder: (String) -> Unit,
    onStreamClick: (String) -> Unit,
    listState: LazyListState,
    contentPadding: PaddingValues,
) {
    val live = state.visibleLiveStreams
    val upcoming = state.visibleUpcoming
    Column(Modifier.fillMaxSize()) {
        CategoryChips(selected = state.category, onSelect = onCategoryChange)
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "live_title") { SectionTitle(stringResource(R.string.foodcast_live_now)) }
            if (live != null) {
                item(key = "live") {
                    if (live.isEmpty()) {
                        EmptyMessage(stringResource(R.string.foodcast_no_live))
                    } else {
                        // Keyed by category, so changing the filter starts the row from its first card.
                        key(state.category) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(live, key = { it.id }) { stream ->
                                    LiveStreamCard(stream = stream, onClick = { onStreamClick(stream.id) })
                                }
                            }
                        }
                    }
                }
            }
            item(key = "upcoming_title") { SectionTitle(stringResource(R.string.foodcast_upcoming)) }
            if (upcoming != null) {
                if (upcoming.isEmpty()) {
                    item(key = "upcoming_empty") { EmptyMessage(stringResource(R.string.foodcast_no_upcoming)) }
                }
                items(upcoming, key = { it.id }) { stream ->
                    UpcomingCard(
                        stream = stream,
                        reminderOn = stream.id in state.reminderIds,
                        onToggleReminder = { onToggleReminder(stream.id) },
                        modifier = Modifier.padding(horizontal = ScreenPadding),
                    )
                }
            }
        }
    }
}

@get:StringRes
private val StreamCategory.label: Int
    get() = when (this) {
        StreamCategory.Quick -> R.string.foodcast_category_quick
        StreamCategory.Budget -> R.string.foodcast_category_budget
        StreamCategory.Baking -> R.string.foodcast_category_baking
        StreamCategory.Filipino -> R.string.foodcast_category_filipino
        StreamCategory.Healthy -> R.string.foodcast_category_healthy
    }

@Composable
private fun CategoryChips(selected: StreamCategory?, onSelect: (StreamCategory?) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(listOf(null) + StreamCategory.entries) { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onSelect(category) },
                label = { Text(stringResource(category?.label ?: R.string.category_all)) },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .padding(start = ScreenPadding, end = ScreenPadding, top = 4.dp)
            .semantics { heading() },
    )
}

@Composable
private fun EmptyMessage(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = ScreenPadding),
    )
}

@Composable
private fun LiveStreamCard(stream: LiveStream, onClick: () -> Unit) {
    MealMateCard(onClick = onClick, contentPadding = 10.dp, modifier = Modifier.width(220.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(124.dp),
        ) {
            ImageOrPlaceholder(
                imageRes = stream.imageRes,
                placeholderIcon = Icons.Outlined.Videocam,
                modifier = Modifier.fillMaxSize(),
            )
            Row(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LiveBadge()
                ViewerCount(stream.viewerCount)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stream.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvatarPlaceholder(size = 24.dp)
            Spacer(Modifier.width(8.dp))
            Text(
                text = stream.hostName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun UpcomingCard(
    stream: UpcomingStream,
    reminderOn: Boolean,
    onToggleReminder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MealMateCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = formatStreamTime(stream.startsAt),
            style = MaterialTheme.typography.labelLarge,
            color = accentTextColor(),
        )
        Spacer(Modifier.height(2.dp))
        Text(text = stream.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stream.hostName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            FilterChip(
                selected = reminderOn,
                onClick = onToggleReminder,
                label = {
                    Text(
                        stringResource(
                            if (reminderOn) R.string.foodcast_reminder_set else R.string.foodcast_remind_me
                        )
                    )
                },
                leadingIcon = {
                    Icon(
                        if (reminderOn) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsNone,
                        contentDescription = null,
                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        }
    }
}

// --- Community ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommunityTab(
    state: FoodCastUiState,
    onToggleLike: (String) -> Unit,
    onRefresh: () -> Unit,
    listState: LazyListState,
    contentPadding: PaddingValues,
) {
    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(state.posts, key = { it.id }) { post ->
                PostCard(post = post, now = state.now, onToggleLike = { onToggleLike(post.id) })
            }
        }
    }
}

@Composable
private fun PostCard(post: CommunityPost, now: Instant, onToggleLike: () -> Unit) {
    MealMateCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvatarPlaceholder()
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = post.authorName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = timeAgo(post.createdAt, now),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        UriImageOrPlaceholder(
            uri = post.photoUri,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f),
        )
        Spacer(Modifier.height(12.dp))
        Text(text = post.caption, style = MaterialTheme.typography.bodyMedium)
        if (post.tags.isNotEmpty()) {
            Text(
                text = post.tags.joinToString(" ") { "#$it" },
                style = MaterialTheme.typography.bodySmall,
                color = accentTextColor(),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            LikeButton(post = post, onToggle = onToggleLike)
            Spacer(Modifier.width(8.dp))
            CommentCount(post.commentCount)
        }
    }
}

@Composable
private fun LikeButton(post: CommunityPost, onToggle: () -> Unit) {
    val description = pluralStringResource(R.plurals.cd_like_post, post.likeCount, post.likeCount)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .toggleable(value = post.likedByMe, role = Role.Checkbox, onValueChange = { onToggle() })
            .semantics { contentDescription = description }
            .heightIn(min = 48.dp)
            .padding(end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (post.likedByMe) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = null,
            tint = if (post.likedByMe) LiveRed else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = formatCount(post.likeCount),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

@Composable
private fun CommentCount(count: Int) {
    val description = pluralStringResource(R.plurals.cd_comments, count, count)
    Row(
        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Outlined.ChatBubbleOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(6.dp))
        Text(text = formatCount(count), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun timeAgo(time: Instant, now: Instant): String {
    if (Duration.between(time, now) < Duration.ofMinutes(1)) return stringResource(R.string.foodcast_just_now)
    return remember(time, now) {
        DateUtils.getRelativeTimeSpanString(
            time.toEpochMilli(),
            now.toEpochMilli(),
            DateUtils.MINUTE_IN_MILLIS,
        ).toString()
    }
}

/** Local date and time, e.g. "Dec 2, 2026, 7:30 AM". */
private fun formatStreamTime(time: Instant): String =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .format(time.atZone(ZoneId.systemDefault()))

private val previewState = FoodCastUiState(
    liveStreams = FakeFoodCastRepository.SAMPLE_STREAMS,
    upcoming = FakeFoodCastRepository.sampleUpcoming(),
    reminderIds = setOf("up-1"),
    posts = FakeFoodCastRepository.samplePosts(),
)

@Preview(name = "FoodCast – live", showBackground = true, showSystemUi = true)
@Composable
private fun FoodCastLivePreview() {
    MealMateTheme(darkTheme = false) {
        FoodCastContent(previewState, {}, {}, {}, {}, {}, {}, {})
    }
}

@Preview(name = "FoodCast – community, dark", showBackground = true, showSystemUi = true)
@Composable
private fun FoodCastCommunityPreview() {
    MealMateTheme(darkTheme = true) {
        FoodCastContent(previewState.copy(tab = FoodCastTab.Community), {}, {}, {}, {}, {}, {}, {})
    }
}
