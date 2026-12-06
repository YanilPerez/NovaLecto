package com.novalecto.presentation.welcome

/**
 * Estado inmutable de la pantalla de bienvenida.
 */
data class WelcomeUiState(
    val appName: String = "NovaLecto",
    val subtitle: String = "",
    val platformName: String = "",
    val isReady: Boolean = false,
)
