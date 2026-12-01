package com.ram.mealmate.data

import com.ram.mealmate.domain.ChatMessage
import com.ram.mealmate.domain.CommunityPost
import com.ram.mealmate.domain.LiveStream
import com.ram.mealmate.domain.StreamCategory
import com.ram.mealmate.domain.UpcomingStream
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.update
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import kotlin.random.Random

/** In-memory FoodCast; everything the user does lasts until the app process ends. */
class FakeFoodCastRepository(
    private val userKey: () -> String = ::currentUserKey,
    private val userName: () -> String = ::currentUserName,
    private val refreshDelayMillis: Long = 1_200,
) : FoodCastRepository {

    /** A post plus the account that wrote it; null for the sample authors. */
    private data class StoredPost(val post: CommunityPost, val authorKey: String?)

    private data class SentMessage(val streamId: String, val authorKey: String, val message: ChatMessage)

    private val posts = MutableStateFlow(samplePosts().map { StoredPost(it, authorKey = null) })
    private val likesByUser = MutableStateFlow<Map<String, Set<String>>>(emptyMap())
    private val remindersByUser = MutableStateFlow<Map<String, Set<String>>>(emptyMap())
    private val followsByUser = MutableStateFlow<Map<String, Set<String>>>(emptyMap())
    private val watchedByUser = MutableStateFlow<Map<String, Set<String>>>(emptyMap())
    private val sentMessages = MutableSharedFlow<SentMessage>(extraBufferCapacity = 64)

    override fun getLiveStreams(): Flow<List<LiveStream>> = flowOf(SAMPLE_STREAMS)

    override fun getUpcomingStreams(): Flow<List<UpcomingStream>> = flow { emit(sampleUpcoming()) }

    override fun getReminderIds(): Flow<Set<String>> = remindersByUser.forCurrentUser()

    override suspend fun setReminder(streamId: String, enabled: Boolean): Result<Unit> =
        remindersByUser.toggle(streamId, enabled)

    override fun getFollowedHosts(): Flow<Set<String>> = followsByUser.forCurrentUser()

    override suspend fun setFollowing(hostName: String, following: Boolean): Result<Unit> =
        followsByUser.toggle(hostName, following)

    override fun getWatchedStreamIds(): Flow<Set<String>> = watchedByUser.forCurrentUser()

    override suspend fun markWatched(streamId: String): Result<Unit> = watchedByUser.toggle(streamId, true)

    override fun getChatMessages(streamId: String): Flow<ChatMessage> {
        val user = userKey()
        val sent = sentMessages
            .filter { it.streamId == streamId }
            .map { it.message.copy(isMine = it.authorKey == user) }
        val fromViewers = flow {
            // Starts somewhere random, so streams don't all show the same conversation.
            var next = Random.nextInt(SAMPLE_CHAT.size)
            while (true) {
                val (author, text) = SAMPLE_CHAT[next % SAMPLE_CHAT.size]
                emit(ChatMessage(id = UUID.randomUUID().toString(), authorName = author, text = text))
                next++
                delay(Random.nextLong(1_500, 4_000))
            }
        }
        return merge(sent, fromViewers)
    }

    override suspend fun sendChatMessage(streamId: String, text: String): Result<Unit> {
        val message = ChatMessage(id = UUID.randomUUID().toString(), authorName = userName(), text = text)
        sentMessages.emit(SentMessage(streamId, userKey(), message))
        return Result.success(Unit)
    }

    override fun getPosts(): Flow<List<CommunityPost>> {
        val user = userKey()
        return combine(posts, likesByUser) { stored, likes ->
            stored.map { (post, authorKey) ->
                post.copy(
                    likeCount = post.likeCount + likes.values.count { post.id in it },
                    likedByMe = post.id in likes[user].orEmpty(),
                    isMine = authorKey == user,
                )
            }
        }
    }

    override suspend fun refreshPosts(): Result<Unit> {
        delay(refreshDelayMillis)
        return Result.success(Unit)
    }

    override suspend fun setPostLiked(postId: String, liked: Boolean): Result<Unit> =
        likesByUser.toggle(postId, liked)

    override suspend fun createPost(caption: String, tags: List<String>, photoUri: String?): Result<Unit> {
        val post = CommunityPost(
            id = UUID.randomUUID().toString(),
            authorName = userName(),
            createdAt = Instant.now(),
            caption = caption,
            tags = tags,
            photoUri = photoUri,
        )
        val stored = StoredPost(post, userKey())
        posts.update { listOf(stored) + it }
        return Result.success(Unit)
    }

    private fun Flow<Map<String, Set<String>>>.forCurrentUser(): Flow<Set<String>> {
        val user = userKey()
        return map { it[user].orEmpty() }
    }

    private fun MutableStateFlow<Map<String, Set<String>>>.toggle(id: String, on: Boolean): Result<Unit> {
        val user = userKey()
        update {
            val ids = it[user].orEmpty()
            it + (user to if (on) ids + id else ids - id)
        }
        return Result.success(Unit)
    }

    companion object {
        val SAMPLE_STREAMS = listOf(
            LiveStream("live-1", "Creamy pasta in 20 minutes", "Chef Mia", 1_284, StreamCategory.Quick),
            LiveStream("live-2", "Budget adobo night", "Kuya Jun", 862, StreamCategory.Budget),
            LiveStream("live-3", "Pizza dough basics", "Bake with Lia", 2_410, StreamCategory.Baking),
            LiveStream("live-4", "Sinigang from scratch", "Nanay Cora", 547, StreamCategory.Filipino),
            LiveStream("live-5", "High-protein lunch bowls", "Fit Paolo", 318, StreamCategory.Healthy),
        )

        /** Relative to today, so "upcoming" is always in the future. */
        fun sampleUpcoming(): List<UpcomingStream> {
            fun at(days: Long, hour: Int, minute: Int = 0): Instant =
                LocalDate.now().plusDays(days).atTime(hour, minute).atZone(ZoneId.systemDefault()).toInstant()
            return listOf(
                UpcomingStream("up-1", "Garlic fried rice, three ways", "Chef Mia", at(1, 7, 30), StreamCategory.Quick),
                UpcomingStream("up-2", "Ube pandesal bake-along", "Bake with Lia", at(1, 16), StreamCategory.Baking),
                UpcomingStream("up-3", "Feed four for ₱200", "Kuya Jun", at(2, 18), StreamCategory.Budget),
                UpcomingStream("up-4", "Meal prep made easy", "Fit Paolo", at(3, 9), StreamCategory.Healthy),
                UpcomingStream("up-5", "Kare-kare for beginners", "Nanay Cora", at(4, 17, 30), StreamCategory.Filipino),
            )
        }

        fun samplePosts(now: Instant = Instant.now()): List<CommunityPost> = listOf(
            CommunityPost(
                "post-1", "Andrea Santos", now.minus(Duration.ofMinutes(12)),
                "First time making chicken creamy pasta and it actually worked!",
                listOf("pasta", "firsttry"), likeCount = 48, commentCount = 6,
            ),
            CommunityPost(
                "post-2", "Miguel Reyes", now.minus(Duration.ofHours(2)),
                "Adobo for the whole week, under ₱250.",
                listOf("budget", "adobo"), likeCount = 131, commentCount = 22,
            ),
            CommunityPost(
                "post-3", "Trisha Lim", now.minus(Duration.ofHours(5)),
                "Homemade pizza night. The dough tip from the livestream is a game changer.",
                listOf("pizza"), likeCount = 87, commentCount = 9,
            ),
            CommunityPost(
                "post-4", "Carlo Dizon", now.minus(Duration.ofDays(1)),
                "Rainy day sinigang. Extra sour, just how we like it.",
                listOf("filipino", "comfortfood"), likeCount = 204, commentCount = 31,
            ),
            CommunityPost(
                "post-5", "Bea Navarro", now.minus(Duration.ofDays(2)),
                "Lunch bowl: brown rice, tofu, lots of greens.",
                listOf("healthy"), likeCount = 65, commentCount = 1,
            ),
        )

        private val SAMPLE_CHAT = listOf(
            "Jessa" to "Hello from Cebu!",
            "Mark" to "That looks so good",
            "Rina" to "How much garlic did you use?",
            "Paulo" to "Cooking along right now",
            "Kim" to "Can I use evaporated milk instead?",
            "Dianne" to "Love the tip about resting it",
            "Leo" to "What brand of pan is that?",
            "Aya" to "First time watching, instant fan",
            "Noel" to "Can you repeat the last step please?",
            "Grace" to "My kids will love this",
            "Vince" to "I'm so hungry now",
            "Ella" to "Saving this for the weekend!",
        )
    }
}
