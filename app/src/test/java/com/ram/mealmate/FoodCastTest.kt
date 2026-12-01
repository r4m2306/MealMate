package com.ram.mealmate

import com.ram.mealmate.data.FakeFoodCastRepository
import com.ram.mealmate.domain.StreamCategory
import com.ram.mealmate.ui.foodcast.CreatePostUiState
import com.ram.mealmate.ui.foodcast.FoodCastUiState
import com.ram.mealmate.ui.foodcast.parseTags
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodCastTest {

    private var user = "ram"
    private val repository = FakeFoodCastRepository(userKey = { user }, userName = { "Ram" }, refreshDelayMillis = 0)

    @Test
    fun createPost_addsToTopOfFeed() = runBlocking {
        val before = repository.getPosts().first()
        repository.createPost("Adobo night", listOf("adobo"), photoUri = null)
        val after = repository.getPosts().first()
        assertEquals("Adobo night", after.first().caption)
        assertTrue(after.first().isMine)
        assertEquals(before, after.drop(1))
    }

    @Test
    fun like_togglesCountForThatUserOnly() = runBlocking {
        val before = repository.getPosts().first().first()
        repository.setPostLiked(before.id, true)
        val liked = repository.getPosts().first().first()
        assertTrue(liked.likedByMe)
        assertEquals(before.likeCount + 1, liked.likeCount)

        user = "other"
        assertFalse(repository.getPosts().first().first().likedByMe)

        user = "ram"
        repository.setPostLiked(before.id, false)
        assertEquals(before, repository.getPosts().first().first())
    }

    @Test
    fun category_filtersLiveAndUpcoming() {
        val state = FoodCastUiState(
            liveStreams = FakeFoodCastRepository.SAMPLE_STREAMS,
            upcoming = FakeFoodCastRepository.sampleUpcoming(),
            category = StreamCategory.Baking,
        )
        assertEquals(listOf("live-3"), state.visibleLiveStreams?.map { it.id })
        assertEquals(listOf("up-2"), state.visibleUpcoming?.map { it.id })
    }

    @Test
    fun post_needsCaption() {
        assertFalse(CreatePostUiState(caption = "  ", tags = "pasta", photoUri = "content://1").canPost)
        assertTrue(CreatePostUiState(caption = "Pasta").canPost)
    }

    @Test
    fun parseTags_cleansInput() {
        assertEquals(listOf("pasta", "budget", "quick"), parseTags(" #Pasta, budget  quick,pasta, # "))
    }
}
