package com.ram.mealmate.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Not a data class, so the password can't end up in a log through toString(). */
class SavedAccount(val email: String, val password: String)

/** The last account that chose "Remember me", kept on this device through logout. */
interface SavedAccountStore {
    /** Null when nothing is saved or it can't be read anymore. */
    suspend fun load(): SavedAccount?

    /** Best effort: never throws, since failing to remember must not block logging in. */
    suspend fun save(account: SavedAccount)
    suspend fun clear()
}

/**
 * Encrypts the password with a key that never leaves the Android Keystore. The file is also left out
 * of backups (see backup_rules.xml and data_extraction_rules.xml), where the key couldn't follow.
 */
class KeystoreSavedAccountStore(context: Context) : SavedAccountStore {

    private val prefs = context.getSharedPreferences("saved_account", Context.MODE_PRIVATE)

    override suspend fun load(): SavedAccount? = withContext(Dispatchers.IO) {
        val email = prefs.getString(KEY_EMAIL, null)
        val iv = prefs.getString(KEY_IV, null)
        val secret = prefs.getString(KEY_SECRET, null)
        if (email == null || iv == null || secret == null) return@withContext null
        runCatching {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(TAG_BITS, decode(iv)))
            cipher.updateAAD(email.toByteArray())
            SavedAccount(email, String(cipher.doFinal(decode(secret))))
        }.getOrNull()
    }

    override suspend fun save(account: SavedAccount) = withContext(Dispatchers.IO) {
        runCatching {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key())
            cipher.updateAAD(account.email.toByteArray())
            val secret = cipher.doFinal(account.password.toByteArray())
            prefs.edit {
                putString(KEY_EMAIL, account.email)
                putString(KEY_IV, encode(cipher.iv))
                putString(KEY_SECRET, encode(secret))
            }
        }
        Unit
    }

    override suspend fun clear() = prefs.edit { clear() }

    private fun key(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
            .apply { init(spec) }
            .generateKey()
    }

    private fun encode(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.NO_WRAP)
    private fun decode(text: String): ByteArray = Base64.decode(text, Base64.NO_WRAP)

    private companion object {
        const val KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "saved_account"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val TAG_BITS = 128
        const val KEY_EMAIL = "email"
        const val KEY_IV = "iv"
        const val KEY_SECRET = "secret"
    }
}
