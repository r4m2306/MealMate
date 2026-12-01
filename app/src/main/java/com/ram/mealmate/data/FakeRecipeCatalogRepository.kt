package com.ram.mealmate.data

import com.ram.mealmate.domain.CatalogRecipe
import com.ram.mealmate.domain.Ingredient
import com.ram.mealmate.domain.RecipeCategory.Breakfast
import com.ram.mealmate.domain.RecipeCategory.BudgetFriendly
import com.ram.mealmate.domain.RecipeCategory.Dinner
import com.ram.mealmate.domain.RecipeCategory.Healthy
import com.ram.mealmate.domain.RecipeCategory.Lunch
import com.ram.mealmate.domain.RecipeReview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Sample recipes; saved hearts last until the app process ends. */
class FakeRecipeCatalogRepository(
    private val userKey: () -> String = ::currentUserKey,
) : RecipeCatalogRepository {

    private val savedByUser = MutableStateFlow<Map<String, Set<String>>>(emptyMap())

    override fun getRecipes(): Flow<List<CatalogRecipe>> = flowOf(SAMPLE_RECIPES)

    override fun observeRecipe(id: String): Flow<CatalogRecipe?> = flowOf(SAMPLE_RECIPES.find { it.id == id })

    override fun getSavedIds(): Flow<Set<String>> {
        val user = userKey()
        return savedByUser.map { it[user].orEmpty() }
    }

    override suspend fun setSaved(id: String, saved: Boolean): Result<Unit> {
        val user = userKey()
        savedByUser.update {
            val ids = it[user].orEmpty()
            it + (user to if (saved) ids + id else ids - id)
        }
        return Result.success(Unit)
    }

    companion object {
        private val SAMPLE_REVIEWS = listOf(
            RecipeReview("Andrea M.", 5, "Easy to follow and the whole family loved it. Will cook this again!"),
            RecipeReview("Paolo R.", 4, "Great flavor for the price. I added a little more garlic."),
        )

        private fun ing(quantity: Double, unit: String, name: String) = Ingredient(name, quantity, unit)
        private fun toTaste(name: String) = Ingredient(name)

        /** The first three share their ids with the foods suggested on Home. */
        val SAMPLE_RECIPES = listOf(
            CatalogRecipe(
                id = "chicken-creamy-pasta", name = "Chicken creamy pasta",
                rating = 5.0, reviewCount = 590, minutes = 30, servings = 4, cost = 320.0,
                categories = setOf(Lunch, Dinner),
                ingredients = listOf(
                    ing(400.0, "g", "pasta"), ing(300.0, "g", "chicken breast, sliced"),
                    ing(1.0, "cup", "all-purpose cream"), ing(0.5, "cup", "grated cheese"),
                    ing(4.0, "cloves", "garlic, minced"), ing(2.0, "tbsp", "butter"), toTaste("salt and pepper"),
                ),
                steps = listOf(
                    "Cook the pasta in salted water until al dente. Save half a cup of the pasta water.",
                    "Season the chicken and brown it in butter for about 6 minutes. Set aside.",
                    "Cook the garlic in the same pan until fragrant, then pour in the cream.",
                    "Stir in the cheese and a splash of pasta water until smooth.",
                    "Toss in the pasta and chicken, season to taste and serve.",
                ),
                reviews = SAMPLE_REVIEWS,
            ),
            CatalogRecipe(
                id = "chicken-creamy-pasta-burger", name = "Chicken Creamy Pasta Burger",
                rating = 5.0, reviewCount = 590, minutes = 35, servings = 2, cost = 240.0,
                categories = setOf(Lunch),
                ingredients = listOf(
                    ing(2.0, "pcs", "burger buns"), ing(2.0, "pcs", "chicken patties"),
                    ing(100.0, "g", "cooked pasta"), ing(0.5, "cup", "all-purpose cream"),
                    ing(2.0, "slices", "cheese"), toTaste("salt and pepper"),
                ),
                steps = listOf(
                    "Fry the chicken patties until golden and cooked through.",
                    "Simmer the cream and cheese, then toss in the cooked pasta.",
                    "Toast the buns in the same pan.",
                    "Stack the patty and creamy pasta in the buns and serve hot.",
                ),
                reviews = SAMPLE_REVIEWS,
            ),
            CatalogRecipe(
                id = "classic-pizza", name = "Classic Pizza",
                rating = 5.0, reviewCount = 590, minutes = 45, servings = 4, cost = 380.0,
                categories = setOf(Lunch, Dinner),
                ingredients = listOf(
                    ing(1.0, "pc", "pizza dough"), ing(0.5, "cup", "tomato sauce"),
                    ing(200.0, "g", "mozzarella"), ing(100.0, "g", "ham, sliced"), ing(1.0, "pc", "bell pepper"),
                ),
                steps = listOf(
                    "Heat the oven to 220°C.",
                    "Stretch the dough onto an oiled tray.",
                    "Spread the tomato sauce, then add the cheese, ham and bell pepper.",
                    "Bake for 12 to 15 minutes until the crust is golden.",
                ),
                reviews = SAMPLE_REVIEWS,
            ),
            CatalogRecipe(
                id = "chicken-adobo", name = "Chicken Adobo",
                rating = 4.9, reviewCount = 812, minutes = 50, servings = 4, cost = 260.0,
                categories = setOf(Lunch, Dinner),
                ingredients = listOf(
                    ing(1.0, "kg", "chicken, cut up"), ing(0.5, "cup", "soy sauce"), ing(0.33, "cup", "vinegar"),
                    ing(6.0, "cloves", "garlic, crushed"), ing(3.0, "pcs", "bay leaves"),
                    ing(1.0, "tsp", "whole peppercorns"),
                ),
                steps = listOf(
                    "Marinate the chicken in soy sauce and garlic for 20 minutes.",
                    "Brown the chicken in a little oil.",
                    "Add the marinade, bay leaves and peppercorns, then simmer for 20 minutes.",
                    "Pour in the vinegar and simmer uncovered, without stirring, for 10 minutes.",
                    "Reduce the sauce to your liking and serve with rice.",
                ),
                reviews = SAMPLE_REVIEWS,
            ),
            CatalogRecipe(
                id = "sinigang-na-baboy", name = "Sinigang na Baboy",
                rating = 4.8, reviewCount = 640, minutes = 75, servings = 5, cost = 345.0,
                categories = setOf(Lunch, Dinner, Healthy),
                ingredients = listOf(
                    ing(750.0, "g", "pork ribs"), ing(1.0, "pack", "sinigang mix"), ing(2.0, "pcs", "tomatoes"),
                    ing(1.0, "pc", "onion"), ing(1.0, "bundle", "kangkong"), ing(1.0, "pc", "labanos, sliced"),
                    ing(2.0, "pcs", "green chili"), toTaste("patis"),
                ),
                steps = listOf(
                    "Boil the pork with the onion and tomatoes, skimming the foam.",
                    "Simmer for 50 minutes until the pork is tender.",
                    "Add the labanos and cook for 5 minutes.",
                    "Stir in the sinigang mix and green chili, then season with patis.",
                    "Add the kangkong, turn off the heat and serve hot.",
                ),
                reviews = SAMPLE_REVIEWS,
            ),
            CatalogRecipe(
                id = "tapsilog", name = "Tapsilog",
                rating = 4.7, reviewCount = 403, minutes = 25, servings = 2, cost = 180.0,
                categories = setOf(Breakfast, BudgetFriendly),
                ingredients = listOf(
                    ing(250.0, "g", "beef tapa"), ing(3.0, "cups", "day-old rice"), ing(2.0, "pcs", "eggs"),
                    ing(5.0, "cloves", "garlic, minced"), toTaste("salt"),
                ),
                steps = listOf(
                    "Pan-fry the tapa until browned and tender.",
                    "Fry the garlic until golden, then stir in the rice and salt.",
                    "Fry the eggs sunny side up.",
                    "Plate the rice, tapa and egg, and serve with spiced vinegar.",
                ),
                reviews = SAMPLE_REVIEWS,
            ),
            CatalogRecipe(
                id = "pancit-canton", name = "Pancit Canton",
                rating = 4.6, reviewCount = 377, minutes = 35, servings = 6, cost = 290.0,
                categories = setOf(Lunch, Dinner),
                ingredients = listOf(
                    ing(500.0, "g", "canton noodles"), ing(200.0, "g", "chicken, sliced"), ing(1.0, "pc", "carrot"),
                    ing(0.25, "head", "cabbage"), ing(0.25, "cup", "soy sauce"), ing(3.0, "cups", "chicken broth"),
                ),
                steps = listOf(
                    "Stir-fry the chicken until cooked through.",
                    "Add the carrot and cabbage and cook for 2 minutes. Set aside.",
                    "Boil the broth and soy sauce, then add the noodles.",
                    "Cook until the liquid is absorbed, toss in the rest and serve with calamansi.",
                ),
                reviews = SAMPLE_REVIEWS,
            ),
            CatalogRecipe(
                id = "ginisang-monggo", name = "Ginisang Monggo",
                rating = 4.5, reviewCount = 265, minutes = 60, servings = 4, cost = 110.0,
                categories = setOf(Lunch, Dinner, BudgetFriendly, Healthy),
                ingredients = listOf(
                    ing(1.0, "cup", "mung beans"), ing(1.0, "bundle", "malunggay leaves"), ing(1.0, "pc", "onion"),
                    ing(4.0, "cloves", "garlic"), ing(2.0, "pcs", "tomatoes"), toTaste("patis"),
                ),
                steps = listOf(
                    "Boil the mung beans for about 40 minutes until soft.",
                    "Sauté the garlic, onion and tomatoes.",
                    "Add the beans with their liquid and simmer for 10 minutes.",
                    "Season with patis, stir in the malunggay and serve.",
                ),
                reviews = SAMPLE_REVIEWS,
            ),
            CatalogRecipe(
                id = "champorado", name = "Champorado",
                rating = 4.8, reviewCount = 318, minutes = 30, servings = 4, cost = 95.0,
                categories = setOf(Breakfast, BudgetFriendly),
                ingredients = listOf(
                    ing(1.0, "cup", "glutinous rice"), ing(5.0, "cups", "water"), ing(4.0, "pcs", "tablea"),
                    ing(0.5, "cup", "sugar"), toTaste("evaporated milk"),
                ),
                steps = listOf(
                    "Boil the glutinous rice in water, stirring often.",
                    "Dissolve the tablea in the pot once the rice starts to soften.",
                    "Simmer until thick, then stir in the sugar.",
                    "Serve warm with a swirl of evaporated milk.",
                ),
                reviews = SAMPLE_REVIEWS,
            ),
            CatalogRecipe(
                id = "kare-kare", name = "Kare-Kare",
                rating = 4.7, reviewCount = 229, minutes = 120, servings = 6, cost = 520.0,
                categories = setOf(Dinner),
                ingredients = listOf(
                    ing(1.0, "kg", "oxtail"), ing(0.75, "cup", "peanut butter"), ing(1.0, "bundle", "sitaw"),
                    ing(2.0, "pcs", "eggplant"), ing(1.0, "bundle", "pechay"), ing(2.0, "tbsp", "annatto powder"),
                    toTaste("bagoong"),
                ),
                steps = listOf(
                    "Boil the oxtail for about 90 minutes until tender. Keep the broth.",
                    "Simmer the broth with the annatto and peanut butter until thick.",
                    "Add the oxtail and cook for 5 minutes.",
                    "Blanch the vegetables and arrange them on top.",
                    "Serve with bagoong on the side.",
                ),
                reviews = SAMPLE_REVIEWS,
            ),
        )
    }
}
