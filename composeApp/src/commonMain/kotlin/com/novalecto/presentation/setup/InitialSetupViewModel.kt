package com.novalecto.presentation.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novalecto.domain.model.Avatar
import com.novalecto.domain.usecase.AccessValidation
import com.novalecto.domain.usecase.CompleteInitialSetupUseCase
import com.novalecto.domain.usecase.EnsureDefaultAvatarsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SetupStep {
    ADMIN_PIN,
    FIRST_PROFILE,
}

data class InitialSetupUiState(
    val step: SetupStep = SetupStep.ADMIN_PIN,
    val pin: String = "",
    val confirmPin: String = "",
    val pinError: String? = null,
    val nickname: String = "",
    val age: Int = 8,
    val avatars: List<Avatar> = emptyList(),
    val selectedAvatarId: Long? = null,
    val profileError: String? = null,
    val isSubmitting: Boolean = false,
    val completedProfileId: Long? = null,
)

class InitialSetupViewModel(
    private val ensureDefaultAvatarsUseCase: EnsureDefaultAvatarsUseCase,
    private val completeInitialSetupUseCase: CompleteInitialSetupUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(InitialSetupUiState())
    val uiState: StateFlow<InitialSetupUiState> = _uiState.asStateFlow()

    init {
        loadAvatars()
    }

    private fun loadAvatars() {
        viewModelScope.launch {
            val avatars = ensureDefaultAvatarsUseCase()
            _uiState.update { state ->
                state.copy(
                    avatars = avatars,
                    selectedAvatarId = state.selectedAvatarId ?: avatars.firstOrNull()?.id,
                )
            }
        }
    }

    fun onPinChange(value: String) {
        _uiState.update { it.copy(pin = value, pinError = null) }
    }

    fun onConfirmPinChange(value: String) {
        _uiState.update { it.copy(confirmPin = value, pinError = null) }
    }

    fun onContinueFromPinStep() {
        val current = _uiState.value
        val error = AccessValidation.validatePinPair(current.pin, current.confirmPin)
        if (error != null) {
            _uiState.update { it.copy(pinError = error) }
            return
        }
        _uiState.update { it.copy(step = SetupStep.FIRST_PROFILE, pinError = null) }
    }

    fun onBackToPinStep() {
        _uiState.update { it.copy(step = SetupStep.ADMIN_PIN, profileError = null) }
    }

    fun onNicknameChange(value: String) {
        _uiState.update { it.copy(nickname = value, profileError = null) }
    }

    fun onAgeChange(value: Int) {
        _uiState.update { it.copy(age = value, profileError = null) }
    }

    fun onAvatarSelected(avatarId: Long) {
        _uiState.update { it.copy(selectedAvatarId = avatarId) }
    }

    fun submitSetup() {
        val current = _uiState.value
        if (current.isSubmitting) return

        val profileError = AccessValidation.validateProfile(current.nickname, current.age)
        if (profileError != null) {
            _uiState.update { it.copy(profileError = profileError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, profileError = null) }
            completeInitialSetupUseCase(
                pin = current.pin,
                confirmPin = current.confirmPin,
                nickname = current.nickname,
                age = current.age,
                avatarId = current.selectedAvatarId,
            ).onSuccess { profile ->
                _uiState.update { it.copy(isSubmitting = false, completedProfileId = profile.id) }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        profileError = throwable.message ?: "No se pudo completar la configuración.",
                    )
                }
            }
        }
    }
}
