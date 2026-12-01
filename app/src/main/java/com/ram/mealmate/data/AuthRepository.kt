package com.ram.mealmate.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.tasks.await

/**
 * Thin wrapper around Firebase Authentication.
 *
 * Firebase persists the signed-in user on the device, so [currentUser] is non-null on
 * the next app launch until [logout] is called.
 */
class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) {
    val currentUser: FirebaseUser?
        get() = auth.currentUser

    val isSignedIn: Boolean
        get() = auth.currentUser != null

    /** Creates the account (which also signs the user in) and stores [fullName] as the display name. */
    suspend fun signUp(fullName: String, email: String, password: String): Result<FirebaseUser> =
        runCatching {
            val user = auth.createUserWithEmailAndPassword(email.trim(), password).await().user
                ?: error("Sign up returned no user")
            val profile = UserProfileChangeRequest.Builder()
                .setDisplayName(fullName.trim())
                .build()
            user.updateProfile(profile).await()
            user
        }

    suspend fun login(email: String, password: String): Result<FirebaseUser> =
        runCatching {
            auth.signInWithEmailAndPassword(email.trim(), password).await().user
                ?: error("Login returned no user")
        }

    suspend fun sendPasswordReset(email: String): Result<Unit> =
        runCatching { auth.sendPasswordResetEmail(email.trim()).await(); Unit }

    fun logout() = auth.signOut()
}
