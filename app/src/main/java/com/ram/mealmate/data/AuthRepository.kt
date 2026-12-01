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
    authProvider: () -> FirebaseAuth = { FirebaseAuth.getInstance() },
) {
    // Lazy, so view models can be created in JVM unit tests, where Firebase isn't initialized.
    private val auth: FirebaseAuth by lazy(authProvider)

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

    suspend fun updateDisplayName(name: String): Result<Unit> =
        runCatching {
            val user = currentUser ?: error("Not signed in")
            val profile = UserProfileChangeRequest.Builder().setDisplayName(name).build()
            user.updateProfile(profile).await()
        }

    fun logout() = auth.signOut()
}
