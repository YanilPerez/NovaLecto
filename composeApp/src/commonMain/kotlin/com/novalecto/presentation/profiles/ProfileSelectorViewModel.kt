package com.novalecto.presentation.profiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novalecto.domain.model.ChildProfileWithAvatar
import com.novalecto.domain.usecase.ObserveProfilesWithAvatarsUseCase
import com.novalecto.domain.usecase.SelectChildProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileSelectorUiState(
    val isLoading: Boolean = true,
    val profiles: List<ChildProfileWithAvatar> = emptyList(),
    val selectedProfileId: Long? = null,
    val errorMessage: String? = null,
)

class ProfileSelectorViewModel(
    private val observeProfilesWithAvatarsUseCase: ObserveProfilesWithAvatarsUseCase,
    private val selectChildProfileUseCase: SelectChildProfileUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileSelectorUiState())
    val uiState: StateFlow<ProfileSelectorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeProfilesWithAvatarsUseCase().collect { list ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        profiles = list,
                    )
                }
            }
        }
    }

    fun onProfileSelected(profileId: Long) {
        viewModelScope.launch {
            selectChildProfileUseCase(profileId)
                .onSuccess {
                    _uiState.update { it.copy(selectedProfileId = profileId, errorMessage = null) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(errorMessage = error.message ?: "No se pudo abrir el perfil.")
                    }
                }
        }
    }

    fun consumeNavigation() {
        _uiState.update { it.copy(selectedProfileId = null) }
    }
}
