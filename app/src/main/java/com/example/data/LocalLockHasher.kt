package com.example.data

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Local-only salted SHA-256 hasher for the optional in-launcher PrismLock
 * PIN / Pattern preview lock. Strictly separate from Android's system keyguard.
 */
object LocalLockHasher {
    private const val SALT_BYTES = 16

    fun hashSecret(secret: String): Pair<String, String> {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val digest = sha256(salt, secret)
        return Base64.encodeToString(salt, Base64.NO_WRAP) to
            Base64.encodeToString(digest, Base64.NO_WRAP)
    }

    fun verifySecret(candidate: String, saltB64: String, expectedHashB64: String): Boolean {
        if (candidate.isBlank() || saltB64.isBlank() || expectedHashB64.isBlank()) return false
        return runCatching {
            val salt = Base64.decode(saltB64, Base64.NO_WRAP)
            val expected = Base64.decode(expectedHashB64, Base64.NO_WRAP)
            val actual = sha256(salt, candidate)
            MessageDigest.isEqual(actual, expected)
        }.getOrDefault(false)
    }

    private fun sha256(salt: ByteArray, secret: String): ByteArray {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        return md.digest(secret.toByteArray(Charsets.UTF_8))
    }
}
