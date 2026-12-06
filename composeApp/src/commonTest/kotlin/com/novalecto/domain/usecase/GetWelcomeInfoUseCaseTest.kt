package com.novalecto.domain.usecase

import com.novalecto.domain.model.AppWelcomeInfo
import com.novalecto.domain.repository.AppMetadataRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class GetWelcomeInfoUseCaseTest {

    @Test
    fun invokeReturnsWelcomeInfoFromRepository() {
        val expected = AppWelcomeInfo(
            appName = "NovaLecto",
            subtitle = "Biblioteca educativa local",
            platformName = "TestPlatform",
        )
        val fakeRepository = object : AppMetadataRepository {
            override fun getWelcomeInfo(): AppWelcomeInfo = expected
        }
        val useCase = GetWelcomeInfoUseCase(fakeRepository)

        val actual = useCase()

        assertEquals(expected, actual)
    }
}
