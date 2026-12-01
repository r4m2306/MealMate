package com.ram.mealmate.data

import com.ram.mealmate.domain.DietaryPreference
import com.ram.mealmate.domain.UserProfile
import kotlinx.coroutines.flow.Flow

/** The signed-in user's profile and settings. Use the shared [Repositories.profile]. */
interface ProfileRepository {
    fun getProfile(): Flow<UserProfile>

    /** Changes the display name of the Firebase account. */
    suspend fun setName(name: String): Result<Unit>
    suspend fun setAvatar(uri: String?): Result<Unit>
    suspend fun setDietaryPreferences(preferences: Set<DietaryPreference>): Result<Unit>
    suspend fun setNotificationsEnabled(enabled: Boolean): Result<Unit>
}
