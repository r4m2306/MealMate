package com.ram.mealmate.data

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.ram.mealmate.domain.Recipe
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class NotSignedInException : IllegalStateException("No user is signed in")

/**
 * Recipes live in the top-level `recipes` collection; each document stores its owner's
 * uid in `userId`. Every query is filtered by the signed-in user's uid, and the
 * Firestore security rules enforce the same ownership on the server.
 */
class RecipeRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) {
    private val recipes get() = firestore.collection(COLLECTION)

    private fun requireUid(): String = auth.currentUser?.uid ?: throw NotSignedInException()

    /** Real-time list of the signed-in user's recipes, newest first. */
    fun getRecipes(): Flow<List<Recipe>> = callbackFlow {
        val uid = requireUid()
        // Sorted on the device so Firestore doesn't need a composite (userId + createdAt) index.
        val registration = recipes.whereEqualTo(FIELD_USER_ID, uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents.orEmpty()
                    .mapNotNull { it.toRecipe() }
                    .sortedByDescending { it.createdAt ?: Long.MAX_VALUE }
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    /** Real-time single recipe; emits null if it doesn't exist or isn't owned by the signed-in user. */
    fun observeRecipe(id: String): Flow<Recipe?> = callbackFlow {
        val uid = requireUid()
        val registration = recipes.document(id).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.toRecipe()?.takeIf { it.userId == uid })
        }
        awaitClose { registration.remove() }
    }

    /** Creates [recipe] for the signed-in user (its id, userId and createdAt are ignored). Returns the new id. */
    suspend fun createRecipe(recipe: Recipe): Result<String> = runCatching {
        val uid = requireUid()
        val doc = recipes.document()
        val data = recipe.editableFields() + mapOf(
            FIELD_USER_ID to uid,
            FIELD_CREATED_AT to FieldValue.serverTimestamp(),
        )
        doc.set(data).awaitOrQueued()
        doc.id
    }

    /** Updates the editable fields of [recipe]; owner and creation time are never changed. */
    suspend fun updateRecipe(recipe: Recipe): Result<Unit> = runCatching {
        requireUid()
        require(recipe.id.isNotBlank()) { "Recipe id is required to update" }
        recipes.document(recipe.id).update(recipe.editableFields()).awaitOrQueued()
    }

    suspend fun deleteRecipe(id: String): Result<Unit> = runCatching {
        requireUid()
        recipes.document(id).delete().awaitOrQueued()
    }

    /**
     * Firestore applies writes to the local cache immediately (so listeners update at once) but
     * only completes the Task once the server confirms. Offline that never happens until the
     * device reconnects, so after a short wait we treat the write as queued instead of blocking
     * the UI. Errors returned by the server within that window (e.g. permission denied) still throw.
     */
    private suspend fun Task<Void>.awaitOrQueued() {
        withTimeoutOrNull(WRITE_CONFIRM_TIMEOUT_MS) { await() }
    }

    private fun Recipe.editableFields(): Map<String, Any> = mapOf(
        FIELD_TITLE to title.trim(),
        FIELD_INGREDIENTS to ingredients,
        FIELD_STEPS to steps,
        FIELD_ESTIMATED_COST to estimatedCost,
        FIELD_MOOD to mood,
    )

    private fun DocumentSnapshot.toRecipe(): Recipe? {
        if (!exists()) return null
        return Recipe(
            id = id,
            userId = getString(FIELD_USER_ID).orEmpty(),
            title = getString(FIELD_TITLE).orEmpty(),
            ingredients = (get(FIELD_INGREDIENTS) as? List<*>).orEmpty().filterIsInstance<String>(),
            steps = (get(FIELD_STEPS) as? List<*>).orEmpty().filterIsInstance<String>(),
            estimatedCost = (get(FIELD_ESTIMATED_COST) as? Number)?.toDouble() ?: 0.0,
            mood = getString(FIELD_MOOD).orEmpty(),
            // ESTIMATE gives a local time for a just-created recipe whose server timestamp is pending.
            createdAt = getTimestamp(FIELD_CREATED_AT, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toDate()?.time,
        )
    }

    private companion object {
        const val COLLECTION = "recipes"
        const val FIELD_USER_ID = "userId"
        const val FIELD_TITLE = "title"
        const val FIELD_INGREDIENTS = "ingredients"
        const val FIELD_STEPS = "steps"
        const val FIELD_ESTIMATED_COST = "estimatedCost"
        const val FIELD_MOOD = "mood"
        const val FIELD_CREATED_AT = "createdAt"
        const val WRITE_CONFIRM_TIMEOUT_MS = 4_000L
    }
}
