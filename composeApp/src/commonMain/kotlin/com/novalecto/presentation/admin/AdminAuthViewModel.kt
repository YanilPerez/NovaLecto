package com.novalecto.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novalecto.domain.usecase.AccessValidation
import com.novalecto.domain.usecase.AuthorizeAdminUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminAuthUiState(
    val pin: String = "",
    val errorMessage: String? = null,
    val isVerifying: Boolean = false,
    val isAuthorized: Boolean = false,
)

class AdminAuthViewModel(
    private val authorizeAdminUseCase: AuthorizeAdminUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminAuthUiState())
    val uiState: StateFlow<AdminAuthUiState> = _uiState.asStateFlow()

    fun onPinChange(value: String) {
        _uiState.update { it.copy(pin = value, errorMessage = null) }
    }

    fun submitPin() {
        val current = _uiState.value
        if (current.isVerifying) return

        val formatError = AccessValidation.validatePin(current.pin)
        if (formatError != null) {
            _uiState.update { it.copy(errorMessage = formatError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isVerifying = true, errorMessage = null) }
            authorizeAdminUseCase(current.pin)
                .onSuccess {
                    _uiState.update { it.copy(isVerifying = false, isAuthorized = true, pin = "") }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isVerifying = false,
                            errorMessage = throwable.message ?: "PIN incorrecto.",
                        )
                    }
                }
        }
    }

    fun consumeAuthorization() {
        _uiState.update { it.copy(isAuthorized = false) }
    }
}
