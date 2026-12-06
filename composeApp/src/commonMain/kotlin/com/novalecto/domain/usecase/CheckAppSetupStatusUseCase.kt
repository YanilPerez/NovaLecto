package com.novalecto.domain.usecase

import com.novalecto.domain.repository.AdministratorRepository
import com.novalecto.domain.repository.ChildProfileRepository
import kotlinx.coroutines.flow.first

data class AppSetupStatus(
    val isAdministratorConfigured: Boolean,
    val hasProfiles: Boolean,
)

/**
 * Comprueba si el dispositivo ya cuenta con administrador y semilla inicial de avatares.
 */
class CheckAppSetupStatusUseCase(
    private val administratorRepository: AdministratorRepository,
    private val childProfileRepository: ChildProfileRepository,
    private val ensureDefaultAvatarsUseCase: EnsureDefaultAvatarsUseCase,
) {
    suspend operator fun invoke(): AppSetupStatus {
        ensureDefaultAvatarsUseCase()
        val hasAdmin = administratorRepository.exists()
        val profiles = childProfileRepository.observeAll().first()
        return AppSetupStatus(
            isAdministratorConfigured = hasAdmin,
            hasProfiles = profiles.isNotEmpty(),
        )
    }
}
