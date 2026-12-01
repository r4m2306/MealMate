package com.ram.mealmate.ui.util

import androidx.annotation.StringRes
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException
import com.ram.mealmate.R

/** Maps Firebase / network failures to a friendly, user-facing message. */
@StringRes
fun Throwable.toUserMessage(): Int = when (this) {
    is FirebaseNetworkException -> R.string.error_network
    is FirebaseTooManyRequestsException -> R.string.error_too_many_requests
    // Weak-password is a subclass of invalid-credentials, so it must be checked first.
    is FirebaseAuthWeakPasswordException -> R.string.error_weak_password
    is FirebaseAuthUserCollisionException -> R.string.error_email_in_use
    is FirebaseAuthInvalidUserException -> when (errorCode) {
        "ERROR_USER_DISABLED" -> R.string.error_user_disabled
        else -> R.string.error_user_not_found
    }
    is FirebaseAuthInvalidCredentialsException -> when (errorCode) {
        "ERROR_INVALID_EMAIL" -> R.string.error_email_invalid
        else -> R.string.error_wrong_credentials
    }
    is FirebaseFirestoreException -> when (code) {
        FirebaseFirestoreException.Code.UNAVAILABLE,
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> R.string.error_network
        FirebaseFirestoreException.Code.PERMISSION_DENIED,
        FirebaseFirestoreException.Code.UNAUTHENTICATED -> R.string.error_permission_denied
        FirebaseFirestoreException.Code.NOT_FOUND -> R.string.error_recipe_not_found
        else -> R.string.error_generic
    }
    else -> R.string.error_generic
}
