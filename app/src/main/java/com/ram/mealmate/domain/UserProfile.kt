package com.ram.mealmate.domain

enum class DietaryPreference { Vegetarian, Vegan, Halal, NoPork, LowSugar, LowCarb, DairyFree }

/**
 * The signed-in user's profile and settings.
 *
 * @property name null when the account has no display name.
 * @property avatarUri picked photo; null shows the placeholder.
 */
data class UserProfile(
    val name: String? = null,
    val email: String = "",
    val avatarUri: String? = null,
    val dietaryPreferences: Set<DietaryPreference> = emptySet(),
    val notificationsEnabled: Boolean = true,
)
