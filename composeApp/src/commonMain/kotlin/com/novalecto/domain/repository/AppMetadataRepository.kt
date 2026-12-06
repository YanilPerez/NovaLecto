package com.novalecto.domain.repository

import com.novalecto.domain.model.AppWelcomeInfo

/**
 * Contrato de dominio para consultar los metadatos iniciales de la aplicación.
 */
interface AppMetadataRepository {
    fun getWelcomeInfo(): AppWelcomeInfo
}
