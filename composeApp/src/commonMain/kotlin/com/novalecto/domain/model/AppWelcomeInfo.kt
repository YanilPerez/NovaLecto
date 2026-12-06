package com.novalecto.domain.model

/**
 * Información básica mostrada en la pantalla inicial de bienvenida.
 */
data class AppWelcomeInfo(
    val appName: String,
    val subtitle: String,
    val platformName: String,
)
