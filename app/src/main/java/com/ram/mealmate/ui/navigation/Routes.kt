package com.ram.mealmate.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val SIGNUP = "signup"

    /** Home = the signed-in user's recipe list. */
    const val HOME = "home"

    const val ARG_RECIPE_ID = "recipeId"
    const val RECIPE_DETAIL = "recipe/{$ARG_RECIPE_ID}"

    /** Add (no recipeId) or Edit (with recipeId) form. */
    const val RECIPE_EDITOR = "recipe_editor?$ARG_RECIPE_ID={$ARG_RECIPE_ID}"

    fun recipeDetail(recipeId: String) = "recipe/$recipeId"

    fun recipeEditor(recipeId: String? = null) =
        if (recipeId == null) "recipe_editor" else "recipe_editor?$ARG_RECIPE_ID=$recipeId"
}
