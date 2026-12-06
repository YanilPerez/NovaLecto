package com.novalecto.domain.usecase

import com.novalecto.core.time.currentTimeMillis
import com.novalecto.domain.repository.AdministratorRepository
import com.novalecto.domain.security.AdminAuthorizationException
import com.novalecto.domain.security.AdminSessionManager
import com.novalecto.domain.security.InvalidAdminPinException
import com.novalecto.domain.security.PinHasher

class AuthorizeAdminUseCase(
    private val administratorRepository: AdministratorRepository,
    private val pinHasher: PinHasher,
    private val adminSessionManager: AdminSessionManager,
) {
    suspend operator fun invoke(rawPin: String): Result<Unit> {
        val admin = administratorRepository.get()
            ?: return Result.failure(IllegalStateException("Aún no existe un administrador configurado."))

        return if (pinHasher.verify(rawPin, admin.pinHash, admin.pinSalt)) {
            adminSessionManager.authorize()
            Result.success(Unit)
        } else {
            Result.failure(InvalidAdminPinException())
        }
    }
}

class LockAdminSessionUseCase(
    private val adminSessionManager: AdminSessionManager,
) {
    operator fun invoke() {
        adminSessionManager.lock()
    }
}

class ChangeAdminPinUseCase(
    private val administratorRepository: AdministratorRepository,
    private val pinHasher: PinHasher,
    private val adminSessionManager: AdminSessionManager,
    private val timeProvider: () -> Long = { currentTimeMillis() },
) {
    suspend operator fun invoke(
        currentPin: String,
        newPin: String,
        confirmNewPin: String,
    ): Result<Unit> {
        if (!adminSessionManager.isAuthorized.value) {
            return Result.failure(AdminAuthorizationException())
        }
        val admin = administratorRepository.get()
            ?: return Result.failure(IllegalStateException("Administrador no encontrado."))

        if (!pinHasher.verify(currentPin, admin.pinHash, admin.pinSalt)) {
            return Result.failure(InvalidAdminPinException("El PIN actual es incorrecto."))
        }
        AccessValidation.validatePinPair(newPin, confirmNewPin)?.let { error ->
            return Result.failure(IllegalArgumentException(error))
        }

        val updatedSecret = pinHasher.hash(newPin)
        administratorRepository.updatePin(
            pinHash = updatedSecret.hash,
            pinSalt = updatedSecret.salt,
            hashAlgorithm = updatedSecret.algorithm,
            updatedAt = timeProvider(),
        )
        return Result.success(Unit)
    }
}
