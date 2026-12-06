package com.novalecto.domain.security

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AdminAuthorizationException(
    message: String = "Se requiere autorización de administrador.",
) : IllegalStateException(message)

class InvalidAdminPinException(
    message: String = "El PIN ingresado no es correcto.",
) : IllegalArgumentException(message)

/**
 * Mantiene el estado de autorización administrativa únicamente en memoria
 * para exigir validación nuevamente al cerrar la aplicación o salir del panel.
 */
class AdminSessionManager {
    private val _isAuthorized = MutableStateFlow(false)
    val isAuthorized: StateFlow<Boolean> = _isAuthorized.asStateFlow()

    fun authorize() {
        _isAuthorized.value = true
    }

    fun lock() {
        _isAuthorized.value = false
    }

    fun requireAuthorized() {
        if (!_isAuthorized.value) {
            throw AdminAuthorizationException()
        }
    }
}
