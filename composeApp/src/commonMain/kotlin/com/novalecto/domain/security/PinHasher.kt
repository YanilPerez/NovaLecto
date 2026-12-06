package com.novalecto.domain.security

/**
 * Resultado criptográfico de derivar un PIN o contraseña local con salt única.
 */
data class HashedSecret(
    val hash: String,
    val salt: String,
    val algorithm: String,
)

/**
 * Contrato de seguridad para evitar almacenar PIN o contraseñas en texto plano.
 */
interface PinHasher {
    fun hash(rawPin: String): HashedSecret
    fun verify(rawPin: String, expectedHash: String, salt: String): Boolean
}
