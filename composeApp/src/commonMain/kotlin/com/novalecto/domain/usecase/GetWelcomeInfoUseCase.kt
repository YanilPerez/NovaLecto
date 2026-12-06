package com.novalecto.domain.usecase

import com.novalecto.domain.model.AppWelcomeInfo
import com.novalecto.domain.repository.AppMetadataRepository

/**
 * Caso de uso inicial que obtiene la información de bienvenida para la capa de presentación.
 */
class GetWelcomeInfoUseCase(
    private val repository: AppMetadataRepository,
) {
    operator fun invoke(): AppWelcomeInfo = repository.getWelcomeInfo()
}
