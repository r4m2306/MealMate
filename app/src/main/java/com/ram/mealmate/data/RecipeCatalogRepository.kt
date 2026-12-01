package com.ram.mealmate.data

import com.ram.mealmate.domain.CatalogRecipe
import kotlinx.coroutines.flow.Flow

/** Recipes everyone can browse, plus which of them the signed-in user has saved. */
interface RecipeCatalogRepository {
    fun getRecipes(): Flow<List<CatalogRecipe>>

    /** Emits null if the recipe doesn't exist. */
    fun observeRecipe(id: String): Flow<CatalogRecipe?>

    fun getSavedIds(): Flow<Set<String>>
    suspend fun setSaved(id: String, saved: Boolean): Result<Unit>
}
