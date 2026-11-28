package com.example.data

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.ownerAuthDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "dispacito_owner_auth"
)

class OwnerAuthStore(private val context: Context) {

    companion object {
        const val AUTHORIZED_OWNER_EMAIL = "owner.2010.mo@gmail.com"
        private const val PBKDF2_ITERATIONS = 120_000
        private const val KEY_LENGTH_BITS = 256
    }

    private val saltKey = stringPreferencesKey("owner_pw_salt")
    private val hashKey = stringPreferencesKey("owner_pw_hash")

    val hasConfiguredPassword: Flow<Boolean> = context.ownerAuthDataStore.data.map { prefs ->
        !prefs[saltKey].isNullOrBlank() && !prefs[hashKey].isNullOrBlank()
    }

    fun isAuthorizedEmail(rawEmail: String): Boolean {
        return rawEmail.trim().equals(AUTHORIZED_OWNER_EMAIL, ignoreCase = true)
    }

    suspend fun setInitialOwnerPassword(rawEmail: String, passwordChars: CharArray): Boolean {
        if (!isAuthorizedEmail(rawEmail)) return false
        if (passwordChars.size < 8) return false
        val current = context.ownerAuthDataStore.data.first()
        if (!current[hashKey].isNullOrBlank()) return false

        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val derived = deriveKey(passwordChars, salt)

        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashB64 = Base64.encodeToString(derived, Base64.NO_WRAP)

        context.ownerAuthDataStore.edit { prefs ->
            prefs[saltKey] = saltB64
            prefs[hashKey] = hashB64
        }
        return true
    }

    suspend fun verifyOwnerCredentials(rawEmail: String, passwordChars: CharArray): Boolean {
        if (!isAuthorizedEmail(rawEmail)) return false
        val prefs = context.ownerAuthDataStore.data.first()
        val saltB64 = prefs[saltKey] ?: return false
        val hashB64 = prefs[hashKey] ?: return false

        val salt = runCatching { Base64.decode(saltB64, Base64.NO_WRAP) }.getOrNull() ?: return false
        val expectedHash = runCatching { Base64.decode(hashB64, Base64.NO_WRAP) }.getOrNull() ?: return false
        val actualHash = deriveKey(passwordChars, salt)
        return MessageDigest.isEqual(expectedHash, actualHash)
    }

    suspend fun updatePassword(
        rawEmail: String,
        currentPassword: CharArray,
        newPassword: CharArray
    ): Boolean {
        if (newPassword.size < 8) return false
        if (!verifyOwnerCredentials(rawEmail, currentPassword)) return false

        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val derived = deriveKey(newPassword, salt)

        context.ownerAuthDataStore.edit { prefs ->
            prefs[saltKey] = Base64.encodeToString(salt, Base64.NO_WRAP)
            prefs[hashKey] = Base64.encodeToString(derived, Base64.NO_WRAP)
        }
        return true
    }

    private fun deriveKey(password: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password, salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return factory.generateSecret(spec).encoded
    }
}
