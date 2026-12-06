package com.novalecto.data.local.security

import com.novalecto.domain.security.HashedSecret
import com.novalecto.domain.security.PinHasher
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Implementación PBKDF2-HMAC-SHA256 con salt aleatoria única por PIN.
 * Compatible con Android API 24+ y JVM sin dependencias externas.
 */
class Pbkdf2PinHasher : PinHasher {

    private val random = SecureRandom()

    override fun hash(rawPin: String): HashedSecret {
        require(rawPin.isNotBlank()) { "El PIN no puede estar vacío." }
        val saltBytes = ByteArray(SALT_BYTES).also { random.nextBytes(it) }
        val derived = deriveKey(rawPin, saltBytes)
        return HashedSecret(
            hash = derived.toHex(),
            salt = saltBytes.toHex(),
            algorithm = ALGORITHM_LABEL,
        )
    }

    override fun verify(rawPin: String, expectedHash: String, salt: String): Boolean {
        if (rawPin.isBlank() || expectedHash.isBlank() || salt.isBlank()) return false
        val saltBytes = salt.hexToBytesOrNull() ?: return false
        val expectedBytes = expectedHash.hexToBytesOrNull() ?: return false
        val actualBytes = deriveKey(rawPin, saltBytes)
        return MessageDigest.isEqual(actualBytes, expectedBytes)
    }

    private fun deriveKey(rawPin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(rawPin.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(PBKDF2_ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun ByteArray.toHex(): String = joinToString(separator = "") { byte ->
        val value = byte.toInt() and 0xFF
        val high = HEX_CHARS[value ushr 4]
        val low = HEX_CHARS[value and 0x0F]
        "$high$low"
    }

    private fun String.hexToBytesOrNull(): ByteArray? {
        if (length % 2 != 0) return null
        return ByteArray(length / 2) { index ->
            val high = digitToHex(this[index * 2]) ?: return null
            val low = digitToHex(this[index * 2 + 1]) ?: return null
            ((high shl 4) or low).toByte()
        }
    }

    private fun digitToHex(ch: Char): Int? = when (ch) {
        in '0'..'9' -> ch - '0'
        in 'a'..'f' -> ch - 'a' + 10
        in 'A'..'F' -> ch - 'A' + 10
        else -> null
    }

    companion object {
        private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
        private const val ALGORITHM_LABEL = "PBKDF2_SHA256"
        private const val SALT_BYTES = 16
        private const val ITERATIONS = 65_536
        private const val KEY_LENGTH_BITS = 256
        private const val HEX_CHARS = "0123456789abcdef"
    }
}

actual fun createPlatformPinHasher(): PinHasher = Pbkdf2PinHasher()
