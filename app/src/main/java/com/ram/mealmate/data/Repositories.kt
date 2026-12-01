package com.ram.mealmate.data

/**
 * The app-wide repositories, shared so every screen sees the same data.
 * Swap the fakes here when the Firebase versions are ready.
 */
object Repositories {
    val recipeCatalog: RecipeCatalogRepository by lazy { FakeRecipeCatalogRepository() }
    val mealTracker: MealTrackerRepository by lazy { FakeMealTrackerRepository() }
}

/** Keys in-memory data by account, so one user's data never shows up for the next one to log in. */
internal fun currentUserKey(): String = AuthRepository().currentUser?.uid.orEmpty()
