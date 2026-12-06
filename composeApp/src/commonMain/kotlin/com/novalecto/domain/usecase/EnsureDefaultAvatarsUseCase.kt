package com.novalecto.domain.usecase

import com.novalecto.domain.model.Avatar
import com.novalecto.domain.model.DefaultAvatarCatalog
import com.novalecto.domain.repository.AvatarRepository
import kotlinx.coroutines.flow.first

/**
 * Garantiza que existan avatares iniciales en la base local sin duplicarlos.
 */
class EnsureDefaultAvatarsUseCase(
    private val avatarRepository: AvatarRepository,
) {
    suspend operator fun invoke(): List<Avatar> {
        val existing = avatarRepository.observeAll().first()
        if (existing.isNotEmpty()) return existing

        DefaultAvatarCatalog.entries.forEach { avatar ->
            if (avatarRepository.getByCode(avatar.code) == null) {
                avatarRepository.insert(avatar)
            }
        }
        return avatarRepository.observeAll().first()
    }
}
