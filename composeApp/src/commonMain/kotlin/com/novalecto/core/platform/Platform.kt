package com.novalecto.core.platform

/**
 * Representa información básica de la plataforma actual de ejecución.
 */
interface Platform {
    val name: String
}

/**
 * Obtiene la implementación de [Platform] correspondiente al sistema operativo actual.
 */
expect fun getPlatform(): Platform
