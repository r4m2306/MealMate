package com.ram.mealmate.ui.screens.auth

import androidx.annotation.StringRes
import com.ram.mealmate.R

/** Pure validation rules shared by Login and Sign Up. Each returns an error string id or null. */
object AuthValidator {
    const val MIN_PASSWORD_LENGTH = 8

    // Plain regex instead of android.util.Patterns so this runs in JVM unit tests.
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    @StringRes
    fun email(value: String): Int? =
        if (EMAIL_REGEX.matches(value.trim())) null else R.string.error_email_invalid

    @StringRes
    fun password(value: String): Int? =
        if (value.length >= MIN_PASSWORD_LENGTH) null else R.string.error_password_short

    @StringRes
    fun fullName(value: String): Int? =
        if (value.isNotBlank()) null else R.string.error_name_required

    @StringRes
    fun confirmPassword(password: String, confirm: String): Int? =
        if (confirm == password && confirm.isNotEmpty()) null else R.string.error_password_mismatch

    @StringRes
    fun terms(accepted: Boolean): Int? =
        if (accepted) null else R.string.error_terms_required
}
