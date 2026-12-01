package com.ram.mealmate.domain

import androidx.annotation.DrawableRes
import java.time.Instant

enum class StreamCategory { Quick, Budget, Baking, Filipino, Healthy }

/**
 * A cooking livestream that is on air right now.
 *
 * @property imageRes thumbnail drawable; null shows the grey placeholder.
 */
data class LiveStream(
    val id: String,
    val title: String,
    val hostName: String,
    val viewerCount: Int,
    val category: StreamCategory,
    @get:DrawableRes val imageRes: Int? = null,
)

/** A scheduled livestream that hasn't started yet. */
data class UpcomingStream(
    val id: String,
    val title: String,
    val hostName: String,
    val startsAt: Instant,
    val category: StreamCategory,
)

/**
 * A post in the Community feed, as seen by the signed-in user.
 *
 * @property photoUri photo picked by the author; null shows the grey placeholder.
 * @property likeCount includes the signed-in user's own like.
 */
data class CommunityPost(
    val id: String,
    val authorName: String,
    val createdAt: Instant,
    val caption: String,
    val tags: List<String> = emptyList(),
    val photoUri: String? = null,
    val likeCount: Int = 0,
    val commentCount: Int = 0,
    val likedByMe: Boolean = false,
    val isMine: Boolean = false,
)

data class ChatMessage(
    val id: String,
    val authorName: String,
    val text: String,
    val isMine: Boolean = false,
)
