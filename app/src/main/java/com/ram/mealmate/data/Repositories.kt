package com.ram.mealmate.data

import android.content.Context

/**
 * The app-wide repositories, shared so every screen sees the same data.
 * Swap the fakes here when the Firebase versions are ready.
 */
object Repositories {
    private lateinit var appContext: Context

    /** Must be called before any screen is shown. */
    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val recipeCatalog: RecipeCatalogRepository by lazy { FakeRecipeCatalogRepository() }
    val mealTracker: MealTrackerRepository by lazy { FakeMealTrackerRepository() }
    val foodCast: FoodCastRepository by lazy { FakeFoodCastRepository() }
    val settings: SettingsRepository by lazy { DeviceSettingsRepository(appContext) }
    val savedAccount: SavedAccountStore by lazy { KeystoreSavedAccountStore(appContext) }
    val profile: ProfileRepository by lazy { DefaultProfileRepository() }
}

/** Keys in-memory data by account, so one user's data never shows up for the next one to log in. */
internal fun currentUserKey(): String = AuthRepository().currentUser?.uid.orEmpty()

/** Name shown on what the user posts; the fallback matches the Home screen's greeting. */
internal fun currentUserName(): String =
    AuthRepository().currentUser?.displayName?.trim()?.takeIf { it.isNotEmpty() } ?: "Foodie"
