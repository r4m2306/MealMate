package com.ram.mealmate.ui.foodcast

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ram.mealmate.R
import com.ram.mealmate.data.FakeFoodCastRepository
import com.ram.mealmate.domain.ChatMessage
import com.ram.mealmate.domain.LiveStream
import com.ram.mealmate.ui.components.FormErrorBanner
import com.ram.mealmate.ui.components.LiveBadge
import com.ram.mealmate.ui.theme.Charcoal
import com.ram.mealmate.ui.theme.LiveRed
import com.ram.mealmate.ui.theme.MealMateTheme
import com.ram.mealmate.ui.theme.SageGreen
import com.ram.mealmate.ui.theme.White
import kotlin.math.PI
import kotlin.math.sin

// The viewer is dark in both themes, like a video player.
private val VideoBackground = Color(0xFF1B1D1B)
private val OverlayDark = Color.Black.copy(alpha = 0.45f)

/** Hearts on screen at once; tapping faster than this drops the extra ones. */
private const val MAX_HEARTS = 20

/** Full-screen livestream with chat over the video. */
@Composable
fun LiveViewerScreen(
    onClose: () -> Unit,
    viewModel: LiveViewerViewModel = viewModel(factory = LiveViewerViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LightSystemBarIcons()
    LiveViewerContent(
        state = state,
        draft = viewModel.draft,
        onDraftChange = viewModel::onDraftChange,
        onSend = viewModel::onSend,
        onToggleFollow = viewModel::onToggleFollow,
        onClose = onClose,
    )
}

/** White status and navigation bar icons while on this screen, since it's always dark. */
@Composable
private fun LightSystemBarIcons() {
    val window = LocalActivity.current?.window ?: return
    val view = LocalView.current
    DisposableEffect(window, view) {
        val bars = WindowCompat.getInsetsController(window, view)
        val status = bars.isAppearanceLightStatusBars
        val navigation = bars.isAppearanceLightNavigationBars
        bars.isAppearanceLightStatusBars = false
        bars.isAppearanceLightNavigationBars = false
        onDispose {
            bars.isAppearanceLightStatusBars = status
            bars.isAppearanceLightNavigationBars = navigation
        }
    }
}

@Composable
fun LiveViewerContent(
    state: LiveViewerUiState,
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onToggleFollow: () -> Unit,
    onClose: () -> Unit,
) {
    val stream = state.stream
    Box(
        Modifier
            .fillMaxSize()
            .background(VideoBackground),
    ) {
        // Video placeholder: fills the screen, behind everything else.
        Icon(
            Icons.Outlined.Videocam,
            contentDescription = null,
            tint = White.copy(alpha = 0.15f),
            modifier = Modifier
                .align(Alignment.Center)
                .size(96.dp),
        )
        // safeDrawing includes the keyboard, so the chat and input move above it.
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(12.dp),
        ) {
            ViewerHeader(
                stream = stream,
                isFollowing = state.isFollowing,
                onToggleFollow = onToggleFollow,
                onClose = onClose,
            )
            if (state.error != null) {
                FormErrorBanner(stringResource(state.error), Modifier.padding(top = 8.dp))
            }
            if (stream != null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.BottomStart,
                ) {
                    ChatList(
                        messages = state.messages,
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .heightIn(max = 320.dp),
                    )
                }
                ChatInput(
                    draft = draft,
                    canSend = draft.isNotBlank(),
                    onDraftChange = onDraftChange,
                    onSend = onSend,
                )
            } else if (state.isLoaded) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.live_unavailable),
                        style = MaterialTheme.typography.titleMedium,
                        color = White,
                    )
                }
            }
        }
    }
}

@Composable
private fun ViewerHeader(
    stream: LiveStream?,
    isFollowing: Boolean,
    onToggleFollow: () -> Unit,
    onClose: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            if (stream != null) {
                AvatarPlaceholder()
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stream.hostName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(Modifier.width(10.dp))
                Button(
                    onClick = onToggleFollow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFollowing) White.copy(alpha = 0.2f) else SageGreen,
                        contentColor = if (isFollowing) White else Charcoal,
                    ),
                ) {
                    Text(stringResource(if (isFollowing) R.string.live_following else R.string.live_follow))
                }
            }
        }
        IconButton(onClick = onClose) {
            Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_live_close), tint = White)
        }
    }
    if (stream != null) {
        Row(
            modifier = Modifier.padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LiveBadge()
            ViewerCount(stream.viewerCount)
            Text(
                text = stream.title,
                style = MaterialTheme.typography.bodyMedium,
                color = White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** @param messages newest first; drawn bottom-up, so the newest is next to the input. */
@Composable
private fun ChatList(messages: List<ChatMessage>, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    val newest = messages.firstOrNull()
    LaunchedEffect(newest?.id) {
        // Follow the chat, unless the user scrolled up to read; their own message always shows.
        if (newest?.isMine == true || listState.firstVisibleItemIndex <= 1) listState.scrollToItem(0)
    }
    LazyColumn(
        state = listState,
        reverseLayout = true,
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items(messages, key = { it.id }) { message -> ChatBubble(message) }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val author = if (message.isMine) stringResource(R.string.live_you) else message.authorName
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = SageGreen, fontWeight = FontWeight.Bold)) { append(author) }
            append("  ")
            append(message.text)
        },
        style = MaterialTheme.typography.bodyMedium,
        color = White,
        modifier = Modifier
            .background(OverlayDark, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

@Composable
private fun ChatInput(
    draft: String,
    canSend: Boolean,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
) {
    Row(
        modifier = Modifier.padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TextField(
            value = draft,
            onValueChange = onDraftChange,
            placeholder = { Text(stringResource(R.string.live_chat_hint)) },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSend() }),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = OverlayDark,
                unfocusedContainerColor = OverlayDark,
                focusedTextColor = White,
                unfocusedTextColor = White,
                focusedPlaceholderColor = White.copy(alpha = 0.7f),
                unfocusedPlaceholderColor = White.copy(alpha = 0.7f),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = SageGreen,
            ),
            modifier = Modifier.weight(1f),
        )
        IconButton(
            onClick = onSend,
            enabled = canSend,
            colors = IconButtonDefaults.iconButtonColors(
                contentColor = White,
                disabledContentColor = White.copy(alpha = 0.4f),
            ),
        ) {
            Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = stringResource(R.string.cd_live_send))
        }
        HeartButton()
    }
}

/** Every tap releases one heart that floats up and fades out. */
@Composable
private fun HeartButton() {
    val hearts = remember { mutableStateListOf<Int>() }
    var nextHeart by remember { mutableIntStateOf(0) }
    Box(contentAlignment = Alignment.Center) {
        hearts.forEach { id ->
            key(id) { FloatingHeart(seed = id, onFinished = { hearts.remove(id) }) }
        }
        IconButton(onClick = { if (hearts.size < MAX_HEARTS) hearts.add(nextHeart++) }) {
            Icon(Icons.Filled.Favorite, contentDescription = stringResource(R.string.cd_live_heart), tint = LiveRed)
        }
    }
}

@Composable
private fun FloatingHeart(seed: Int, onFinished: () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = 1_400, easing = LinearOutSlowInEasing))
        onFinished()
    }
    // Neighbouring hearts sway in opposite directions, so quick taps spread out.
    val sway = if (seed % 2 == 0) 1f else -1f
    Icon(
        Icons.Filled.Favorite,
        contentDescription = null,
        tint = LiveRed,
        modifier = Modifier.graphicsLayer {
            val p = progress.value
            translationY = -220.dp.toPx() * p
            translationX = sway * 14.dp.toPx() * sin(p * 2 * PI).toFloat()
            scaleX = 1f + 0.4f * p
            scaleY = 1f + 0.4f * p
            alpha = 1f - p
        },
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LiveViewerPreview() {
    MealMateTheme(darkTheme = false) {
        LiveViewerContent(
            state = LiveViewerUiState(
                stream = FakeFoodCastRepository.SAMPLE_STREAMS.first(),
                isLoaded = true,
                messages = listOf(
                    ChatMessage("2", "Foodie", "Trying this tonight!", isMine = true),
                    ChatMessage("1", "Jessa", "Hello from Cebu!"),
                ),
            ),
            draft = "",
            onDraftChange = {},
            onSend = {},
            onToggleFollow = {},
            onClose = {},
        )
    }
}
