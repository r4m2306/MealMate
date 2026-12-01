package com.ram.mealmate.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val SIGNUP = "signup"

    /** Home dashboard. */
    const val HOME = "home"

    /** Recipe catalog tab. [ARG_COOK_AT_HOME] turns on the Cook at Home banner. */
    const val ARG_COOK_AT_HOME = "cookAtHome"
    const val RECIPES = "recipes?$ARG_COOK_AT_HOME={$ARG_COOK_AT_HOME}"

    /** The signed-in user's own recipe list. */
    const val MY_RECIPES = "my_recipes"

    const val FOODCAST = "foodcast"
    const val CREATE_POST = "create_post"
    const val MEAL_TRACKER = "meal_tracker"
    const val PROFILE = "profile"

    /** Full-screen viewer of one livestream. */
    const val ARG_STREAM_ID = "streamId"
    const val FOODCAST_LIVE = "foodcast_live/{$ARG_STREAM_ID}"

    // Placeholder destinations until their screens are built.
    const val NOTIFICATIONS = "notifications"

    const val ARG_RECIPE_ID = "recipeId"
    const val RECIPE_DETAIL = "recipe/{$ARG_RECIPE_ID}"

    /** A catalog recipe; [RECIPE_DETAIL] is for the user's own recipes. */
    const val CATALOG_DETAIL = "recipe_detail/{$ARG_RECIPE_ID}"
    const val COOKING_MODE = "cooking/{$ARG_RECIPE_ID}"

    /** Add (no recipeId) or Edit (with recipeId) form. */
    const val RECIPE_EDITOR = "recipe_editor?$ARG_RECIPE_ID={$ARG_RECIPE_ID}"

    fun recipeDetail(recipeId: String) = "recipe/$recipeId"

    fun recipes(cookAtHome: Boolean = false) = "recipes?$ARG_COOK_AT_HOME=$cookAtHome"

    fun catalogDetail(recipeId: String) = "recipe_detail/$recipeId"

    fun foodCastLive(streamId: String) = "foodcast_live/$streamId"

    fun cookingMode(recipeId: String) = "cooking/$recipeId"

    fun recipeEditor(recipeId: String? = null) =
        if (recipeId == null) "recipe_editor" else "recipe_editor?$ARG_RECIPE_ID=$recipeId"
}
