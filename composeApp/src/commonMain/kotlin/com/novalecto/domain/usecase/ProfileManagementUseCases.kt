package com.novalecto.domain.usecase

import com.novalecto.core.time.currentTimeMillis
import com.novalecto.domain.model.ChildIsolatedSummary
import com.novalecto.domain.model.ChildProfile
import com.novalecto.domain.model.ChildProfileWithAvatar
import com.novalecto.domain.repository.AdministratorRepository
import com.novalecto.domain.repository.AvatarRepository
import com.novalecto.domain.repository.ChildProfileRepository
import com.novalecto.domain.repository.FavoriteBookRepository
import com.novalecto.domain.repository.ReadingProgressRepository
import com.novalecto.domain.security.AdminAuthorizationException
import com.novalecto.domain.security.AdminSessionManager
import com.novalecto.domain.security.InvalidAdminPinException
import com.novalecto.domain.security.PinHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

class ObserveProfilesWithAvatarsUseCase(
    private val childProfileRepository: ChildProfileRepository,
    private val avatarRepository: AvatarRepository,
) {
    operator fun invoke(): Flow<List<ChildProfileWithAvatar>> = combine(
        childProfileRepository.observeAll(),
        avatarRepository.observeAll(),
    ) { profiles, avatars ->
        val avatarsById = avatars.associateBy { it.id }
        profiles.map { profile ->
            ChildProfileWithAvatar(
                profile = profile,
                avatar = profile.avatarId?.let { avatarsById[it] },
            )
        }
    }
}

class SelectChildProfileUseCase(
    private val childProfileRepository: ChildProfileRepository,
    private val timeProvider: () -> Long = { currentTimeMillis() },
) {
    suspend operator fun invoke(profileId: Long): Result<ChildProfile> {
        val existing = childProfileRepository.getById(profileId)
            ?: return Result.failure(IllegalArgumentException("Perfil no encontrado."))
        val now = timeProvider()
        childProfileRepository.setActiveProfile(profileId, updatedAt = now)
        return Result.success(existing.copy(isActive = true, updatedAt = now))
    }
}

class CreateChildProfileByAdminUseCase(
    private val childProfileRepository: ChildProfileRepository,
    private val adminSessionManager: AdminSessionManager,
    private val timeProvider: () -> Long = { currentTimeMillis() },
) {
    suspend operator fun invoke(
        nickname: String,
        age: Int,
        avatarId: Long?,
    ): Result<ChildProfile> {
        if (!adminSessionManager.isAuthorized.value) {
            return Result.failure(AdminAuthorizationException())
        }
        AccessValidation.validateProfile(nickname, age)?.let { error ->
            return Result.failure(IllegalArgumentException(error))
        }

        val now = timeProvider()
        val profile = ChildProfile(
            administratorId = 1L,
            nickname = nickname.trim(),
            age = age,
            avatarId = avatarId,
            isActive = false,
            createdAt = now,
            updatedAt = now,
        )
        val id = childProfileRepository.insert(profile)
        return Result.success(profile.copy(id = id))
    }
}

class UpdateChildProfileByAdminUseCase(
    private val childProfileRepository: ChildProfileRepository,
    private val adminSessionManager: AdminSessionManager,
    private val timeProvider: () -> Long = { currentTimeMillis() },
) {
    suspend operator fun invoke(
        profileId: Long,
        nickname: String,
        age: Int,
        avatarId: Long?,
    ): Result<ChildProfile> {
        if (!adminSessionManager.isAuthorized.value) {
            return Result.failure(AdminAuthorizationException())
        }
        val existing = childProfileRepository.getById(profileId)
            ?: return Result.failure(IllegalArgumentException("El perfil no existe."))
        AccessValidation.validateProfile(nickname, age)?.let { error ->
            return Result.failure(IllegalArgumentException(error))
        }

        val updated = existing.copy(
            nickname = nickname.trim(),
            age = age,
            avatarId = avatarId,
            updatedAt = timeProvider(),
        )
        childProfileRepository.update(updated)
        return Result.success(updated)
    }
}

class DeleteChildProfileByAdminUseCase(
    private val childProfileRepository: ChildProfileRepository,
    private val administratorRepository: AdministratorRepository,
    private val pinHasher: PinHasher,
    private val adminSessionManager: AdminSessionManager,
) {
    suspend operator fun invoke(
        profileId: Long,
        confirmationPin: String,
    ): Result<Unit> {
        if (!adminSessionManager.isAuthorized.value) {
            return Result.failure(AdminAuthorizationException())
        }
        val admin = administratorRepository.get()
            ?: return Result.failure(IllegalStateException("Administrador no encontrado."))
        if (!pinHasher.verify(confirmationPin, admin.pinHash, admin.pinSalt)) {
            return Result.failure(InvalidAdminPinException("PIN de autorización incorrecto para eliminar el perfil."))
        }

        childProfileRepository.deleteById(profileId)
        return Result.success(Unit)
    }
}

/**
 * Expone exclusivamente los datos pertenecientes al [profileId] indicado,
 * garantizando separación estricta entre perfiles infantiles.
 */
class ObserveChildIsolatedSummaryUseCase(
    private val childProfileRepository: ChildProfileRepository,
    private val avatarRepository: AvatarRepository,
    private val readingProgressRepository: ReadingProgressRepository,
    private val favoriteBookRepository: FavoriteBookRepository,
) {
    operator fun invoke(profileId: Long): Flow<ChildIsolatedSummary?> {
        if (profileId <= 0L) return flowOf(null)
        return combine(
            childProfileRepository.observeAll(),
            avatarRepository.observeAll(),
            readingProgressRepository.observeByProfile(profileId),
            favoriteBookRepository.observeFavoriteBooks(profileId),
        ) { profiles, avatars, progressList, favorites ->
            val profile = profiles.firstOrNull { it.id == profileId } ?: return@combine null
            val avatar = profile.avatarId?.let { id -> avatars.firstOrNull { it.id == id } }
            ChildIsolatedSummary(
                profile = profile,
                avatar = avatar,
                startedBooksCount = progressList.size,
                completedBooksCount = progressList.count { it.isCompleted },
                favoriteBooksCount = favorites.size,
            )
        }
    }
}
