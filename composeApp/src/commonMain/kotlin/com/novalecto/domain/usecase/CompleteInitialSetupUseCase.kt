package com.novalecto.domain.usecase

import com.novalecto.core.time.currentTimeMillis
import com.novalecto.domain.model.ChildProfile
import com.novalecto.domain.repository.AdministratorRepository
import com.novalecto.domain.repository.ChildProfileRepository
import com.novalecto.domain.security.PinHasher

/**
 * Realiza la configuración inicial del único administrador del dispositivo
 * y crea el primer perfil infantil.
 */
class CompleteInitialSetupUseCase(
    private val administratorRepository: AdministratorRepository,
    private val childProfileRepository: ChildProfileRepository,
    private val pinHasher: PinHasher,
    private val timeProvider: () -> Long = { currentTimeMillis() },
) {
    suspend operator fun invoke(
        pin: String,
        confirmPin: String,
        nickname: String,
        age: Int,
        avatarId: Long?,
    ): Result<ChildProfile> {
        if (administratorRepository.exists()) {
            return Result.failure(IllegalStateException("La aplicación ya fue configurada."))
        }
        AccessValidation.validatePinPair(pin, confirmPin)?.let { error ->
            return Result.failure(IllegalArgumentException(error))
        }
        AccessValidation.validateProfile(nickname, age)?.let { error ->
            return Result.failure(IllegalArgumentException(error))
        }

        val now = timeProvider()
        val secret = pinHasher.hash(pin)
        administratorRepository.save(
            pinHash = secret.hash,
            pinSalt = secret.salt,
            hashAlgorithm = secret.algorithm,
            timestamp = now,
        )

        val profile = ChildProfile(
            administratorId = 1L,
            nickname = nickname.trim(),
            age = age,
            avatarId = avatarId,
            isActive = true,
            createdAt = now,
            updatedAt = now,
        )
        val insertedId = childProfileRepository.insert(profile)
        return Result.success(profile.copy(id = insertedId))
    }
}
