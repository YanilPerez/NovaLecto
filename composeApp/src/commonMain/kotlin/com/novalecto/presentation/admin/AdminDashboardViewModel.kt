package com.novalecto.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novalecto.domain.model.Avatar
import com.novalecto.domain.model.ChildProfileWithAvatar
import com.novalecto.domain.repository.AvatarRepository
import com.novalecto.domain.security.AdminSessionManager
import com.novalecto.domain.usecase.ChangeAdminPinUseCase
import com.novalecto.domain.usecase.CreateChildProfileByAdminUseCase
import com.novalecto.domain.usecase.DeleteChildProfileByAdminUseCase
import com.novalecto.domain.usecase.EnsureDefaultAvatarsUseCase
import com.novalecto.domain.usecase.LockAdminSessionUseCase
import com.novalecto.domain.usecase.ObserveProfilesWithAvatarsUseCase
import com.novalecto.domain.usecase.UpdateChildProfileByAdminUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileDialogState(
    val editingProfileId: Long? = null,
    val nickname: String = "",
    val age: Int = 8,
    val selectedAvatarId: Long? = null,
    val errorMessage: String? = null,
    val isSaving: Boolean = false,
)

data class DeleteProfileDialogState(
    val profileId: Long,
    val nickname: String,
    val confirmationPin: String = "",
    val errorMessage: String? = null,
    val isDeleting: Boolean = false,
)

data class ChangePinDialogState(
    val currentPin: String = "",
    val newPin: String = "",
    val confirmNewPin: String = "",
    val errorMessage: String? = null,
    val isSaving: Boolean = false,
)

data class AdminDashboardUiState(
    val isAuthorized: Boolean = false,
    val profiles: List<ChildProfileWithAvatar> = emptyList(),
    val avatars: List<Avatar> = emptyList(),
    val statusMessage: String? = null,
    val profileDialog: ProfileDialogState? = null,
    val deleteDialog: DeleteProfileDialogState? = null,
    val changePinDialog: ChangePinDialogState? = null,
)

class AdminDashboardViewModel(
    private val adminSessionManager: AdminSessionManager,
    private val observeProfilesWithAvatarsUseCase: ObserveProfilesWithAvatarsUseCase,
    private val avatarRepository: AvatarRepository,
    private val ensureDefaultAvatarsUseCase: EnsureDefaultAvatarsUseCase,
    private val createChildProfileByAdminUseCase: CreateChildProfileByAdminUseCase,
    private val updateChildProfileByAdminUseCase: UpdateChildProfileByAdminUseCase,
    private val deleteChildProfileByAdminUseCase: DeleteChildProfileByAdminUseCase,
    private val changeAdminPinUseCase: ChangeAdminPinUseCase,
    private val lockAdminSessionUseCase: LockAdminSessionUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AdminDashboardUiState(isAuthorized = adminSessionManager.isAuthorized.value),
    )
    val uiState: StateFlow<AdminDashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            adminSessionManager.isAuthorized.collect { authorized ->
                _uiState.update { it.copy(isAuthorized = authorized) }
            }
        }
        viewModelScope.launch {
            ensureDefaultAvatarsUseCase()
            avatarRepository.observeAll().collect { avatars ->
                _uiState.update { it.copy(avatars = avatars) }
            }
        }
        viewModelScope.launch {
            observeProfilesWithAvatarsUseCase().collect { profiles ->
                _uiState.update { it.copy(profiles = profiles) }
            }
        }
    }

    fun openCreateProfileDialog() {
        val defaultAvatarId = _uiState.value.avatars.firstOrNull()?.id
        _uiState.update {
            it.copy(
                profileDialog = ProfileDialogState(
                    editingProfileId = null,
                    age = 8,
                    selectedAvatarId = defaultAvatarId,
                ),
                statusMessage = null,
            )
        }
    }

    fun openEditProfileDialog(item: ChildProfileWithAvatar) {
        _uiState.update {
            it.copy(
                profileDialog = ProfileDialogState(
                    editingProfileId = item.profile.id,
                    nickname = item.profile.nickname,
                    age = item.profile.age,
                    selectedAvatarId = item.profile.avatarId ?: it.avatars.firstOrNull()?.id,
                ),
                statusMessage = null,
            )
        }
    }

    fun dismissProfileDialog() {
        _uiState.update { it.copy(profileDialog = null) }
    }

    fun onProfileNicknameChange(value: String) {
        _uiState.update { state ->
            state.copy(profileDialog = state.profileDialog?.copy(nickname = value, errorMessage = null))
        }
    }

    fun onProfileAgeChange(value: Int) {
        _uiState.update { state ->
            state.copy(profileDialog = state.profileDialog?.copy(age = value, errorMessage = null))
        }
    }

    fun onProfileAvatarSelected(avatarId: Long) {
        _uiState.update { state ->
            state.copy(profileDialog = state.profileDialog?.copy(selectedAvatarId = avatarId))
        }
    }

    fun saveProfileDialog() {
        val dialog = _uiState.value.profileDialog ?: return
        if (dialog.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(profileDialog = dialog.copy(isSaving = true, errorMessage = null)) }
            val result = if (dialog.editingProfileId == null) {
                createChildProfileByAdminUseCase(
                    nickname = dialog.nickname,
                    age = dialog.age,
                    avatarId = dialog.selectedAvatarId,
                )
            } else {
                updateChildProfileByAdminUseCase(
                    profileId = dialog.editingProfileId,
                    nickname = dialog.nickname,
                    age = dialog.age,
                    avatarId = dialog.selectedAvatarId,
                )
            }

            result.onSuccess {
                val msg = if (dialog.editingProfileId == null) {
                    "Perfil creado correctamente."
                } else {
                    "Perfil actualizado."
                }
                _uiState.update { it.copy(profileDialog = null, statusMessage = msg) }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        profileDialog = dialog.copy(
                            isSaving = false,
                            errorMessage = throwable.message ?: "No se pudo guardar el perfil.",
                        ),
                    )
                }
            }
        }
    }

    fun openDeleteProfileDialog(item: ChildProfileWithAvatar) {
        _uiState.update {
            it.copy(
                deleteDialog = DeleteProfileDialogState(
                    profileId = item.profile.id,
                    nickname = item.profile.nickname,
                ),
                statusMessage = null,
            )
        }
    }

    fun dismissDeleteProfileDialog() {
        _uiState.update { it.copy(deleteDialog = null) }
    }

    fun onDeleteConfirmationPinChange(pin: String) {
        _uiState.update { state ->
            state.copy(
                deleteDialog = state.deleteDialog?.copy(confirmationPin = pin, errorMessage = null),
            )
        }
    }

    fun confirmDeleteProfile() {
        val dialog = _uiState.value.deleteDialog ?: return
        if (dialog.isDeleting) return

        viewModelScope.launch {
            _uiState.update { it.copy(deleteDialog = dialog.copy(isDeleting = true, errorMessage = null)) }
            deleteChildProfileByAdminUseCase(
                profileId = dialog.profileId,
                confirmationPin = dialog.confirmationPin,
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        deleteDialog = null,
                        statusMessage = "Perfil \"${dialog.nickname}\" eliminado.",
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        deleteDialog = dialog.copy(
                            isDeleting = false,
                            errorMessage = throwable.message ?: "No se pudo eliminar el perfil.",
                        ),
                    )
                }
            }
        }
    }

    fun openChangePinDialog() {
        _uiState.update { it.copy(changePinDialog = ChangePinDialogState(), statusMessage = null) }
    }

    fun dismissChangePinDialog() {
        _uiState.update { it.copy(changePinDialog = null) }
    }

    fun onCurrentPinChange(value: String) {
        _uiState.update { state ->
            state.copy(changePinDialog = state.changePinDialog?.copy(currentPin = value, errorMessage = null))
        }
    }

    fun onNewPinChange(value: String) {
        _uiState.update { state ->
            state.copy(changePinDialog = state.changePinDialog?.copy(newPin = value, errorMessage = null))
        }
    }

    fun onConfirmNewPinChange(value: String) {
        _uiState.update { state ->
            state.copy(changePinDialog = state.changePinDialog?.copy(confirmNewPin = value, errorMessage = null))
        }
    }

    fun submitChangePin() {
        val dialog = _uiState.value.changePinDialog ?: return
        if (dialog.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(changePinDialog = dialog.copy(isSaving = true, errorMessage = null)) }
            changeAdminPinUseCase(
                currentPin = dialog.currentPin,
                newPin = dialog.newPin,
                confirmNewPin = dialog.confirmNewPin,
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        changePinDialog = null,
                        statusMessage = "PIN administrativo actualizado.",
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        changePinDialog = dialog.copy(
                            isSaving = false,
                            errorMessage = throwable.message ?: "No se pudo cambiar el PIN.",
                        ),
                    )
                }
            }
        }
    }

    fun lockAndExit() {
        lockAdminSessionUseCase()
    }
}
