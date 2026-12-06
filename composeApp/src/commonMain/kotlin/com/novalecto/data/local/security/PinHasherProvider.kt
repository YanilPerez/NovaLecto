package com.novalecto.data.local.security

import com.novalecto.domain.security.PinHasher

/**
 * Proveedor específico por plataforma para hashing criptográfico seguro de PIN.
 */
expect fun createPlatformPinHasher(): PinHasher
