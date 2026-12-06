package com.novalecto.data.local.security

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class PinHasherTest {

    private val hasher = Pbkdf2PinHasher()

    @Test
    fun hashNeverStoresPlaintextAndUsesUniqueSalt() {
        val rawPin = "2468"
        val first = hasher.hash(rawPin)
        val second = hasher.hash(rawPin)

        assertNotEquals(rawPin, first.hash)
        assertFalse(first.hash.contains(rawPin))
        assertNotEquals(first.salt, second.salt)
        assertNotEquals(first.hash, second.hash)
    }

    @Test
    fun verifyMatchesOnlyCorrectPinAndSalt() {
        val secret = hasher.hash("9317")

        assertTrue(hasher.verify("9317", secret.hash, secret.salt))
        assertFalse(hasher.verify("0000", secret.hash, secret.salt))
        assertFalse(hasher.verify("9317", secret.hash, "invalid_salt"))
    }
}
