package com.novalecto.domain

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.novalecto.core.dispatcher.AppDispatchers
import com.novalecto.data.local.database.NovaLectoDatabaseFactory
import com.novalecto.data.local.db.NovaLectoDatabase
import com.novalecto.data.local.security.Pbkdf2PinHasher
import com.novalecto.data.repository.AdministratorRepositoryImpl
import com.novalecto.data.repository.AvatarRepositoryImpl
import com.novalecto.data.repository.BookRepositoryImpl
import com.novalecto.data.repository.ChildProfileRepositoryImpl
import com.novalecto.data.repository.FavoriteBookRepositoryImpl
import com.novalecto.data.repository.ReadingProgressRepositoryImpl
import com.novalecto.domain.model.Book
import com.novalecto.domain.model.BookAgeGroup
import com.novalecto.domain.model.BookDifficulty
import com.novalecto.domain.model.BookGenre
import com.novalecto.domain.model.BookLength
import com.novalecto.domain.model.PublicationStatus
import com.novalecto.domain.model.ReadingProgress
import com.novalecto.domain.security.AdminAuthorizationException
import com.novalecto.domain.security.AdminSessionManager
import com.novalecto.domain.security.InvalidAdminPinException
import com.novalecto.domain.usecase.AuthorizeAdminUseCase
import com.novalecto.domain.usecase.ChangeAdminPinUseCase
import com.novalecto.domain.usecase.CheckAppSetupStatusUseCase
import com.novalecto.domain.usecase.CompleteInitialSetupUseCase
import com.novalecto.domain.usecase.CreateChildProfileByAdminUseCase
import com.novalecto.domain.usecase.DeleteChildProfileByAdminUseCase
import com.novalecto.domain.usecase.EnsureDefaultAvatarsUseCase
import com.novalecto.domain.usecase.LockAdminSessionUseCase
import com.novalecto.domain.usecase.ObserveChildIsolatedSummaryUseCase
import com.novalecto.domain.usecase.ObserveProfilesWithAvatarsUseCase
import com.novalecto.domain.usecase.SelectChildProfileUseCase
import com.novalecto.domain.usecase.UpdateChildProfileByAdminUseCase
import java.nio.file.Files
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class AccessAndProfilesIntegrationTest {

    private val testDispatchers = object : AppDispatchers {
        override val main: CoroutineDispatcher = Dispatchers.Unconfined
        override val io: CoroutineDispatcher = Dispatchers.Unconfined
        override val default: CoroutineDispatcher = Dispatchers.Unconfined
    }

    private fun openFileDriver(path: String, createSchema: Boolean): SqlDriver {
        val properties = Properties().apply { put("foreign_keys", "true") }
        val driver = JdbcSqliteDriver(url = "jdbc:sqlite:$path", properties = properties)
        if (createSchema) {
            NovaLectoDatabase.Schema.create(driver)
        }
        return driver
    }

    @Test
    fun setupCreateTwoProfilesPersistAcrossRestartAndIsolateProgress() = runBlocking {
        val dbFile = Files.createTempFile("novalecto-access-", ".db").toFile()
        val hasher = Pbkdf2PinHasher()
        var firstProfileId: Long
        var secondProfileId: Long

        try {
            // Sesión 1: Primera ejecución -> configurar administrador y crear dos perfiles
            openFileDriver(dbFile.absolutePath, createSchema = true).use { driver1 ->
                val db = NovaLectoDatabaseFactory.create(driver1)
                val adminRepo = AdministratorRepositoryImpl(db, testDispatchers)
                val avatarRepo = AvatarRepositoryImpl(db, testDispatchers)
                val profileRepo = ChildProfileRepositoryImpl(db, testDispatchers)
                val bookRepo = BookRepositoryImpl(db, testDispatchers)
                val progressRepo = ReadingProgressRepositoryImpl(db, testDispatchers)
                val favoriteRepo = FavoriteBookRepositoryImpl(db, testDispatchers)
                val session = AdminSessionManager()

                val ensureAvatars = EnsureDefaultAvatarsUseCase(avatarRepo)
                val checkSetup = CheckAppSetupStatusUseCase(adminRepo, profileRepo, ensureAvatars)

                val initialStatus = checkSetup()
                assertFalse(initialStatus.isAdministratorConfigured)
                assertFalse(initialStatus.hasProfiles)

                val avatars = ensureAvatars()
                assertTrue(avatars.size >= 2)

                // Configurar administrador (PIN 2580) y primer perfil infantil
                val completeSetup = CompleteInitialSetupUseCase(adminRepo, profileRepo, hasher) { 1_000L }
                val firstProfile = completeSetup(
                    pin = "2580",
                    confirmPin = "2580",
                    nickname = "Sofi",
                    age = 9,
                    avatarId = avatars[0].id,
                ).getOrThrow()
                firstProfileId = firstProfile.id

                // Autorizar administrador y crear segundo perfil infantil
                val authorizeAdmin = AuthorizeAdminUseCase(adminRepo, hasher, session)
                assertTrue(authorizeAdmin("2580").isSuccess)

                val createProfile = CreateChildProfileByAdminUseCase(profileRepo, session) { 2_000L }
                val secondProfile = createProfile(
                    nickname = "Mateo",
                    age = 11,
                    avatarId = avatars[1].id,
                ).getOrThrow()
                secondProfileId = secondProfile.id

                // Insertar dos libros de prueba interna en DB para comprobar aislamiento de progreso entre perfiles
                val book1Id = bookRepo.insertBook(
                    Book(
                        title = "Libro Uno",
                        description = "Prueba aislamiento",
                        author = "Autor",
                        ageGroup = BookAgeGroup.AGE_8_9,
                        genre = BookGenre.ADVENTURE,
                        difficulty = BookDifficulty.EASY,
                        lengthCategory = BookLength.SHORT,
                        publicationStatus = PublicationStatus.PUBLISHED,
                        isReviewed = true,
                        createdAt = 10L,
                        updatedAt = 10L,
                    ),
                )
                val book2Id = bookRepo.insertBook(
                    Book(
                        title = "Libro Dos",
                        description = "Prueba aislamiento",
                        author = "Autor",
                        ageGroup = BookAgeGroup.AGE_10_11,
                        genre = BookGenre.SCIENCE,
                        difficulty = BookDifficulty.MEDIUM,
                        lengthCategory = BookLength.LONG,
                        publicationStatus = PublicationStatus.PUBLISHED,
                        isReviewed = true,
                        createdAt = 11L,
                        updatedAt = 11L,
                    ),
                )

                // Sofi lee Libro Uno y lo marca favorito; Mateo lee ambos y completa uno
                progressRepo.upsert(
                    ReadingProgress(
                        profileId = firstProfileId,
                        bookId = book1Id,
                        progressPercent = 40.0,
                        isCompleted = false,
                        lastReadAt = 3_000L,
                    ),
                )
                favoriteRepo.addFavorite(firstProfileId, book1Id, addedAt = 3_100L)

                progressRepo.upsert(
                    ReadingProgress(
                        profileId = secondProfileId,
                        bookId = book1Id,
                        progressPercent = 100.0,
                        isCompleted = true,
                        lastReadAt = 4_000L,
                        completedAt = 4_000L,
                    ),
                )
                progressRepo.upsert(
                    ReadingProgress(
                        profileId = secondProfileId,
                        bookId = book2Id,
                        progressPercent = 65.0,
                        isCompleted = false,
                        lastReadAt = 4_100L,
                    ),
                )
            }

            // Sesión 2: Simular cerrar y volver a abrir la aplicación (nuevo driver, nuevo AdminSessionManager)
            openFileDriver(dbFile.absolutePath, createSchema = false).use { driver2 ->
                val db = NovaLectoDatabaseFactory.create(driver2)
                val adminRepo = AdministratorRepositoryImpl(db, testDispatchers)
                val avatarRepo = AvatarRepositoryImpl(db, testDispatchers)
                val profileRepo = ChildProfileRepositoryImpl(db, testDispatchers)
                val progressRepo = ReadingProgressRepositoryImpl(db, testDispatchers)
                val favoriteRepo = FavoriteBookRepositoryImpl(db, testDispatchers)
                val reopenedSession = AdminSessionManager()

                val checkSetup = CheckAppSetupStatusUseCase(
                    adminRepo,
                    profileRepo,
                    EnsureDefaultAvatarsUseCase(avatarRepo),
                )
                val reopenedStatus = checkSetup()
                assertTrue(reopenedStatus.isAdministratorConfigured)
                assertTrue(reopenedStatus.hasProfiles)

                // La sesión admin inicia bloqueada tras reiniciar la aplicación
                assertFalse(reopenedSession.isAuthorized.value)

                // Comprobar que ambos perfiles siguen disponibles con sus avatares
                val profiles = ObserveProfilesWithAvatarsUseCase(profileRepo, avatarRepo)().first()
                assertEquals(2, profiles.size)
                assertEquals(listOf("Sofi", "Mateo"), profiles.map { it.profile.nickname })
                assertNotNull(profiles[0].avatar)
                assertNotNull(profiles[1].avatar)

                // Comprobar que un perfil NO puede consultar el progreso ni favoritos del otro
                val observeIsolated = ObserveChildIsolatedSummaryUseCase(
                    profileRepo,
                    avatarRepo,
                    progressRepo,
                    favoriteRepo,
                )

                val sofiSummary = observeIsolated(firstProfileId).first()
                val mateoSummary = observeIsolated(secondProfileId).first()

                assertNotNull(sofiSummary)
                assertNotNull(mateoSummary)

                assertEquals(1, sofiSummary.startedBooksCount)
                assertEquals(0, sofiSummary.completedBooksCount)
                assertEquals(1, sofiSummary.favoriteBooksCount)

                assertEquals(2, mateoSummary.startedBooksCount)
                assertEquals(1, mateoSummary.completedBooksCount)
                assertEquals(0, mateoSummary.favoriteBooksCount)

                // Seleccionar a Mateo cambia el perfil activo correctamente
                SelectChildProfileUseCase(profileRepo).invoke(secondProfileId).getOrThrow()
                assertEquals(secondProfileId, profileRepo.observeActiveProfile().first()?.id)
            }
        } finally {
            dbFile.delete()
        }
    }

    @Test
    fun administrativeAreaRequiresAuthorizationForAllOperations() = runBlocking {
        val properties = Properties().apply { put("foreign_keys", "true") }
        JdbcSqliteDriver(url = JdbcSqliteDriver.IN_MEMORY, properties = properties).use { driver ->
            NovaLectoDatabase.Schema.create(driver)
            val db = NovaLectoDatabaseFactory.create(driver)
            val adminRepo = AdministratorRepositoryImpl(db, testDispatchers)
            val profileRepo = ChildProfileRepositoryImpl(db, testDispatchers)
            val hasher = Pbkdf2PinHasher()
            val session = AdminSessionManager()

            val setup = CompleteInitialSetupUseCase(adminRepo, profileRepo, hasher) { 100L }
            val firstProfile = setup("1357", "1357", "Lucía", 10, null).getOrThrow()

            val authorize = AuthorizeAdminUseCase(adminRepo, hasher, session)
            val lock = LockAdminSessionUseCase(session)
            val createProfile = CreateChildProfileByAdminUseCase(profileRepo, session) { 200L }
            val updateProfile = UpdateChildProfileByAdminUseCase(profileRepo, session) { 300L }
            val deleteProfile = DeleteChildProfileByAdminUseCase(profileRepo, adminRepo, hasher, session)
            val changePin = ChangeAdminPinUseCase(adminRepo, hasher, session) { 400L }

            // 1. Sin autorización de sesión, todas las operaciones administrativas deben rechazarse
            assertTrue(createProfile("Pablo", 8, null).exceptionOrNull() is AdminAuthorizationException)
            assertTrue(updateProfile(firstProfile.id, "Lucía M", 11, null).exceptionOrNull() is AdminAuthorizationException)
            assertTrue(deleteProfile(firstProfile.id, "1357").exceptionOrNull() is AdminAuthorizationException)
            assertTrue(changePin("1357", "2468", "2468").exceptionOrNull() is AdminAuthorizationException)

            // 2. Un PIN incorrecto no autoriza la sesión
            assertTrue(authorize("9999").exceptionOrNull() is InvalidAdminPinException)
            assertFalse(session.isAuthorized.value)

            // 3. Con PIN correcto se autoriza la sesión y operan crear/editar/cambiar PIN/eliminar
            assertTrue(authorize("1357").isSuccess)
            assertTrue(session.isAuthorized.value)

            val created = createProfile("Pablo", 8, null).getOrThrow()
            updateProfile(created.id, "Pablo R", 9, null).getOrThrow()
            assertEquals("Pablo R", profileRepo.getById(created.id)?.nickname)

            // Eliminar con PIN equivocado debe fallar aunque la sesión esté abierta
            assertTrue(deleteProfile(created.id, "0000").exceptionOrNull() is InvalidAdminPinException)
            assertNotNull(profileRepo.getById(created.id))

            // Cambiar PIN requiere el PIN actual correcto
            assertTrue(changePin("0000", "2468", "2468").exceptionOrNull() is InvalidAdminPinException)
            assertTrue(changePin("1357", "2468", "2468").isSuccess)

            // Eliminar con el nuevo PIN autorizado funciona
            assertTrue(deleteProfile(created.id, "2468").isSuccess)
            assertEquals(1, profileRepo.observeAll().first().size)

            // Al bloquear sesión vuelve a requerir PIN
            lock()
            assertFalse(session.isAuthorized.value)
            assertTrue(createProfile("Nuevo", 8, null).exceptionOrNull() is AdminAuthorizationException)
            assertTrue(authorize("1357").exceptionOrNull() is InvalidAdminPinException)
            assertTrue(authorize("2468").isSuccess)
        }
    }
}
