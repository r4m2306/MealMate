package com.ram.mealmate.data

import com.ram.mealmate.domain.FoodItem
import com.ram.mealmate.domain.LiveStream
import com.ram.mealmate.domain.MealSummary
import kotlinx.coroutines.flow.Flow

/** Everything the Home screen shows, as streams so a Firebase version can push live updates. */
interface HomeRepository {
    fun getSuggestedFoods(): Flow<List<FoodItem>>
    fun getLiveStreams(): Flow<List<LiveStream>>
    fun getMealSummary(): Flow<MealSummary>
    fun hasUnreadNotifications(): Flow<Boolean>
    suspend fun markNotificationsRead(): Result<Unit>
}
