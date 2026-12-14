package com.example.data

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class HashedPasscode(
  val saltBase64: String,
  val hashBase64: String,
)

object AdminPasswordHasher {
  private const val ITERATIONS = 10000
  private const val KEY_LENGTH_BITS = 256
  private const val SALT_BYTES = 16

  fun hashPasscode(passcode: String): HashedPasscode {
    val salt = ByteArray(SALT_BYTES)
    SecureRandom().nextBytes(salt)
    val hash = deriveKey(passcode, salt)
    return HashedPasscode(
      saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP),
      hashBase64 = Base64.encodeToString(hash, Base64.NO_WRAP),
    )
  }

  fun verifyPasscode(passcode: String, saltBase64: String, expectedHashBase64: String): Boolean {
    if (passcode.isBlank() || saltBase64.isBlank() || expectedHashBase64.isBlank()) return false
    return runCatching {
      val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
      val expected = Base64.decode(expectedHashBase64, Base64.NO_WRAP)
      val actual = deriveKey(passcode, salt)
      MessageDigest.isEqual(actual, expected)
    }.getOrDefault(false)
  }

  private fun deriveKey(passcode: String, salt: ByteArray): ByteArray {
    val spec = PBEKeySpec(passcode.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
    return try {
      SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    } finally {
      spec.clearPassword()
    }
  }
}
