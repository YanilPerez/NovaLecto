package com.novalecto.presentation.welcome

import androidx.lifecycle.ViewModel
import com.novalecto.domain.usecase.GetWelcomeInfoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel MVVM para la pantalla inicial de bienvenida.
 */
class WelcomeViewModel(
    private val getWelcomeInfoUseCase: GetWelcomeInfoUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WelcomeUiState())
    val uiState: StateFlow<WelcomeUiState> = _uiState.asStateFlow()

    init {
        loadWelcomeInfo()
    }

    private fun loadWelcomeInfo() {
        val info = getWelcomeInfoUseCase()
        _uiState.value = WelcomeUiState(
            appName = info.appName,
            subtitle = info.subtitle,
            platformName = info.platformName,
            isReady = true,
        )
    }
}
