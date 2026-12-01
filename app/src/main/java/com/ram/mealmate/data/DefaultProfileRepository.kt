package com.ram.mealmate.data

import com.ram.mealmate.domain.DietaryPreference
import com.ram.mealmate.domain.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Name and email come from the Firebase account. The avatar and settings are in memory, so they last
 * until the app process ends.
 */
class DefaultProfileRepository(
    private val userKey: () -> String = ::currentUserKey,
    private val loadAccount: () -> UserProfile = ::currentAccount,
    private val updateAccountName: suspend (String) -> Result<Unit> = { AuthRepository().updateDisplayName(it) },
) : ProfileRepository {

    private val profileByUser = MutableStateFlow<Map<String, UserProfile>>(emptyMap())

    override fun getProfile(): Flow<UserProfile> {
        val user = userKey()
        // Read once: after logging out, a screen still animating away must not lose its name.
        val account = loadAccount()
        return profileByUser.map { it[user] ?: account }
    }

    override suspend fun setName(name: String): Result<Unit> {
        // Taken before the request, in case the user logs out while it runs.
        val user = userKey()
        val account = loadAccount()
        return updateAccountName(name).onSuccess { change(user, account) { it.copy(name = name) } }
    }

    override suspend fun setAvatar(uri: String?): Result<Unit> = change { it.copy(avatarUri = uri) }

    override suspend fun setDietaryPreferences(preferences: Set<DietaryPreference>): Result<Unit> =
        change { it.copy(dietaryPreferences = preferences) }

    override suspend fun setNotificationsEnabled(enabled: Boolean): Result<Unit> =
        change { it.copy(notificationsEnabled = enabled) }

    private fun change(
        user: String = userKey(),
        account: UserProfile = loadAccount(),
        transform: (UserProfile) -> UserProfile,
    ): Result<Unit> {
        profileByUser.update { it + (user to transform(it[user] ?: account)) }
        return Result.success(Unit)
    }
}

private fun currentAccount(): UserProfile {
    val user = AuthRepository().currentUser
    return UserProfile(
        name = user?.displayName?.trim()?.takeIf { it.isNotEmpty() },
        email = user?.email.orEmpty(),
    )
}
