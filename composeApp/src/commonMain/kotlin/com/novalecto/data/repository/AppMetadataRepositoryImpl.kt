package com.novalecto.data.repository

import com.novalecto.core.platform.Platform
import com.novalecto.domain.model.AppWelcomeInfo
import com.novalecto.domain.repository.AppMetadataRepository

class AppMetadataRepositoryImpl(
    private val platform: Platform,
) : AppMetadataRepository {
    override fun getWelcomeInfo(): AppWelcomeInfo = AppWelcomeInfo(
        appName = "NovaLecto",
        subtitle = "Tu biblioteca educativa local para aprender y disfrutar leyendo",
        platformName = platform.name,
    )
}
