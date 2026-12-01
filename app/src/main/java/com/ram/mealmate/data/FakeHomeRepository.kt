package com.ram.mealmate.data

import com.ram.mealmate.domain.FoodItem
import com.ram.mealmate.domain.LiveStream
import com.ram.mealmate.domain.MealSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** In-memory sample data until the Firebase-backed [HomeRepository] exists. */
class FakeHomeRepository(
    private val tracker: MealTrackerRepository = Repositories.mealTracker,
) : HomeRepository {

    private val unread = MutableStateFlow(true)

    override fun getSuggestedFoods(): Flow<List<FoodItem>> = flowOf(SAMPLE_FOODS)

    override fun getLiveStreams(): Flow<List<LiveStream>> = flowOf(SAMPLE_STREAMS)

    override fun getMealSummary(): Flow<MealSummary> =
        tracker.getBudgetLeft().map { SAMPLE_SUMMARY.copy(budgetLeft = it) }

    override fun hasUnreadNotifications(): Flow<Boolean> = unread

    override suspend fun markNotificationsRead(): Result<Unit> {
        unread.value = false
        return Result.success(Unit)
    }

    companion object {
        val SAMPLE_FOODS = listOf(
            FoodItem(id = "chicken-creamy-pasta", name = "Chicken creamy pasta", rating = 5, reviewCount = 590),
            FoodItem(id = "chicken-creamy-pasta-burger", name = "Chicken Creamy Pasta Burger", rating = 5, reviewCount = 590),
            FoodItem(id = "classic-pizza", name = "Classic Pizza", rating = 5, reviewCount = 590),
        )

        val SAMPLE_STREAMS = listOf(
            LiveStream(id = "live-1", title = "Creamy pasta in 20 minutes"),
            LiveStream(id = "live-2", title = "Budget adobo night"),
            LiveStream(id = "live-3", title = "Pizza dough basics"),
        )

        val SAMPLE_SUMMARY = MealSummary(budgetLeft = 350.0, dietScore = "Good")
    }
}
