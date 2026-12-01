package com.ram.mealmate.data

import com.ram.mealmate.domain.ChatMessage
import com.ram.mealmate.domain.CommunityPost
import com.ram.mealmate.domain.LiveStream
import com.ram.mealmate.domain.UpcomingStream
import kotlinx.coroutines.flow.Flow

/** Livestreams and the community feed, as streams so a Firebase version can push live updates. */
interface FoodCastRepository {
    fun getLiveStreams(): Flow<List<LiveStream>>
    fun getUpcomingStreams(): Flow<List<UpcomingStream>>

    /** Ids of the upcoming streams the user asked to be reminded about. */
    fun getReminderIds(): Flow<Set<String>>
    suspend fun setReminder(streamId: String, enabled: Boolean): Result<Unit>

    fun getFollowedHosts(): Flow<Set<String>>
    suspend fun setFollowing(hostName: String, following: Boolean): Result<Unit>

    /** Ids of the livestreams the user has opened. */
    fun getWatchedStreamIds(): Flow<Set<String>>
    suspend fun markWatched(streamId: String): Result<Unit>

    /** Chat messages, one by one, from the moment of collecting. Includes the user's own. */
    fun getChatMessages(streamId: String): Flow<ChatMessage>
    suspend fun sendChatMessage(streamId: String, text: String): Result<Unit>

    /** Community feed, newest first. */
    fun getPosts(): Flow<List<CommunityPost>>
    suspend fun refreshPosts(): Result<Unit>
    suspend fun setPostLiked(postId: String, liked: Boolean): Result<Unit>
    suspend fun createPost(caption: String, tags: List<String>, photoUri: String?): Result<Unit>
}
