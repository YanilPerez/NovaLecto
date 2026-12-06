package com.novalecto.presentation.startup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novalecto.domain.usecase.CheckAppSetupStatusUseCase
import com.novalecto.domain.usecase.EnsureDemoLibraryUseCase
import com.novalecto.domain.usecase.EnsureLocalDictionaryUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface StartupTarget {
    data object Loading : StartupTarget
    data object InitialSetup : StartupTarget
    data object ProfileSelector : StartupTarget
}

class StartupViewModel(
    private val checkAppSetupStatusUseCase: CheckAppSetupStatusUseCase,
    private val ensureDemoLibraryUseCase: EnsureDemoLibraryUseCase,
    private val ensureLocalDictionaryUseCase: EnsureLocalDictionaryUseCase,
) : ViewModel() {

    private val _target = MutableStateFlow<StartupTarget>(StartupTarget.Loading)
    val target: StateFlow<StartupTarget> = _target.asStateFlow()

    init {
        resolveInitialDestination()
    }

    fun resolveInitialDestination() {
        viewModelScope.launch {
            val status = checkAppSetupStatusUseCase()
            ensureDemoLibraryUseCase()
            ensureLocalDictionaryUseCase()
            _target.value = if (status.isAdministratorConfigured) {
                StartupTarget.ProfileSelector
            } else {
                StartupTarget.InitialSetup
            }
        }
    }
}
