package com.ram.mealmate.domain

import androidx.annotation.DrawableRes

/** What a catalog recipe can be filtered by on the Recipes screen. */
enum class RecipeCategory { Breakfast, Lunch, Dinner, BudgetFriendly, Healthy }

/** @property quantity amount for the recipe's base servings; null for "to taste" ingredients. */
data class Ingredient(
    val name: String,
    val quantity: Double? = null,
    val unit: String = "",
)

data class RecipeReview(
    val author: String,
    val rating: Int,
    val comment: String,
)

/**
 * A recipe everyone can browse. (The user's own saved recipes are [Recipe].)
 *
 * @property servings how many people [ingredients] and [cost] are for.
 * @property cost estimated total cost in Philippine pesos.
 * @property imageRes drawable to show; null shows the grey placeholder.
 */
data class CatalogRecipe(
    val id: String,
    val name: String,
    val rating: Double,
    val reviewCount: Int,
    val minutes: Int,
    val servings: Int,
    val cost: Double,
    val categories: Set<RecipeCategory>,
    val ingredients: List<Ingredient>,
    val steps: List<String>,
    val reviews: List<RecipeReview>,
    @get:DrawableRes val imageRes: Int? = null,
)
