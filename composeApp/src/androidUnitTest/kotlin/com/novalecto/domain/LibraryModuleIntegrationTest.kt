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
import com.novalecto.domain.model.BookAgeGroup
import com.novalecto.domain.model.BookDifficulty
import com.novalecto.domain.model.BookGenre
import com.novalecto.domain.model.LibraryFilter
import com.novalecto.domain.model.LibrarySection
import com.novalecto.domain.model.PublicationStatus
import com.novalecto.domain.model.ReadingProgress
import com.novalecto.domain.security.AdminSessionManager
import com.novalecto.domain.usecase.AuthorizeAdminUseCase
import com.novalecto.domain.usecase.CompleteInitialSetupUseCase
import com.novalecto.domain.usecase.ContinueReadingBookUseCase
import com.novalecto.domain.usecase.CreateChildProfileByAdminUseCase
import com.novalecto.domain.usecase.EnsureDefaultAvatarsUseCase
import com.novalecto.domain.usecase.EnsureDemoLibraryUseCase
import com.novalecto.domain.usecase.ObserveBookDetailUseCase
import com.novalecto.domain.usecase.ObserveLibraryCatalogUseCase
import com.novalecto.domain.usecase.SelectChildProfileUseCase
import com.novalecto.domain.usecase.ToggleFavoriteBookUseCase
import java.nio.file.Files
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class LibraryModuleIntegrationTest {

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

    private fun openInMemoryDriver(): SqlDriver {
        val properties = Properties().apply { put("foreign_keys", "true") }
        return JdbcSqliteDriver(url = JdbcSqliteDriver.IN_MEMORY, properties = properties).also {
            NovaLectoDatabase.Schema.create(it)
        }
    }

    @Test
    fun publishedBooksExcludeDraftsAndPendingReviewAndSupportSearchAndFilters() = runBlocking {
        openInMemoryDriver().use { driver ->
            val db = NovaLectoDatabaseFactory.create(driver)
            val adminRepo = AdministratorRepositoryImpl(db, testDispatchers)
            val profileRepo = ChildProfileRepositoryImpl(db, testDispatchers)
            val bookRepo = BookRepositoryImpl(db, testDispatchers)
            val favoriteRepo = FavoriteBookRepositoryImpl(db, testDispatchers)
            val progressRepo = ReadingProgressRepositoryImpl(db, testDispatchers)
            val hasher = Pbkdf2PinHasher()

            val profile = CompleteInitialSetupUseCase(adminRepo, profileRepo, hasher) { 100L }
                .invoke("1234", "1234", "Sofi", 9, null)
                .getOrThrow()

            EnsureDemoLibraryUseCase(bookRepo) { 200L }.invoke()
            // Ejecutar una segunda vez no debe duplicar libros
            EnsureDemoLibraryUseCase(bookRepo) { 300L }.invoke()

            val allStoredBooks = bookRepo.observeAllBooks().first()
            assertEquals(8, allStoredBooks.size)

            val filterFlow = MutableStateFlow(LibraryFilter())
            val observeCatalog = ObserveLibraryCatalogUseCase(bookRepo, favoriteRepo, progressRepo)
            val observeDetail = ObserveBookDetailUseCase(bookRepo, favoriteRepo, progressRepo)

            // 1. Mostrar solo libros publicados y revisados (6 publicados, 2 ocultos: borrador y pendiente)
            val initialSnapshot = observeCatalog(profile.id, filterFlow).first()
            assertEquals(6, initialSnapshot.totalPublishedCount)
            assertEquals(6, initialSnapshot.books.size)
            assertTrue(initialSnapshot.books.all {
                it.book.publicationStatus == PublicationStatus.PUBLISHED && it.book.isReviewed
            })
            assertFalse(initialSnapshot.books.any { it.book.title.contains("Borrador") })
            assertFalse(initialSnapshot.books.any { it.book.title.contains("Pendiente") })

            // Los libros no publicados tampoco se pueden abrir en detalle
            val draftBook = allStoredBooks.first { it.publicationStatus == PublicationStatus.DRAFT }
            val pendingBook = allStoredBooks.first { !it.isReviewed && it.publicationStatus != PublicationStatus.DRAFT }
            assertNull(observeDetail(profile.id, draftBook.id).first())
            assertNull(observeDetail(profile.id, pendingBook.id).first())

            // 2. Buscar por título (directo e insensible a tildes)
            filterFlow.value = LibraryFilter(query = "Estrellas")
            val starsSearch = observeCatalog(profile.id, filterFlow).first()
            assertEquals(listOf("El Faro de las Estrellas"), starsSearch.books.map { it.book.title })

            filterFlow.value = LibraryFilter(query = "brujula")
            val compassSearch = observeCatalog(profile.id, filterFlow).first()
            assertEquals(listOf("La Brújula del Bosque Dorado"), compassSearch.books.map { it.book.title })

            // 3. Filtrar por edad, género y dificultad
            filterFlow.value = LibraryFilter(ageGroup = BookAgeGroup.AGE_8_9)
            assertEquals(2, observeCatalog(profile.id, filterFlow).first().books.size)

            filterFlow.value = LibraryFilter(genre = BookGenre.ADVENTURE)
            assertEquals(2, observeCatalog(profile.id, filterFlow).first().books.size)

            filterFlow.value = LibraryFilter(
                ageGroup = BookAgeGroup.AGE_12_PLUS,
                genre = BookGenre.ADVENTURE,
                difficulty = BookDifficulty.CHALLENGING,
            )
            val combinedFilter = observeCatalog(profile.id, filterFlow).first()
            assertEquals(listOf("La Ciudad bajo las Nubes"), combinedFilter.books.map { it.book.title })

            filterFlow.value = LibraryFilter(genre = BookGenre.SCIENCE, difficulty = BookDifficulty.EASY)
            assertTrue(observeCatalog(profile.id, filterFlow).first().books.isEmpty())
        }
    }

    @Test
    fun favoritesRecentReadsAndContinueReadingAreIsolatedPerProfileAndPersistAcrossRestart() = runBlocking {
        val dbFile = Files.createTempFile("novalecto-library-", ".db").toFile()
        val hasher = Pbkdf2PinHasher()
        val sofiId: Long
        val mateoId: Long
        val faroBookId: Long
        val relojBookId: Long

        try {
            // Sesión 1: crear dos perfiles, agregar/quitar favoritos, iniciar lectura y cambiar de perfil
            openFileDriver(dbFile.absolutePath, createSchema = true).use { driver1 ->
                val db = NovaLectoDatabaseFactory.create(driver1)
                val adminRepo = AdministratorRepositoryImpl(db, testDispatchers)
                val avatarRepo = AvatarRepositoryImpl(db, testDispatchers)
                val profileRepo = ChildProfileRepositoryImpl(db, testDispatchers)
                val bookRepo = BookRepositoryImpl(db, testDispatchers)
                val favoriteRepo = FavoriteBookRepositoryImpl(db, testDispatchers)
                val progressRepo = ReadingProgressRepositoryImpl(db, testDispatchers)
                val session = AdminSessionManager()

                val avatars = EnsureDefaultAvatarsUseCase(avatarRepo).invoke()
                val sofi = CompleteInitialSetupUseCase(adminRepo, profileRepo, hasher) { 100L }
                    .invoke("2468", "2468", "Sofi", 9, avatars.first().id)
                    .getOrThrow()
                sofiId = sofi.id

                AuthorizeAdminUseCase(adminRepo, hasher, session).invoke("2468").getOrThrow()
                val mateo = CreateChildProfileByAdminUseCase(profileRepo, session) { 200L }
                    .invoke("Mateo", 11, avatars.last().id)
                    .getOrThrow()
                mateoId = mateo.id

                EnsureDemoLibraryUseCase(bookRepo) { 300L }.invoke()

                val filterFlow = MutableStateFlow(LibraryFilter())
                val observeCatalog = ObserveLibraryCatalogUseCase(bookRepo, favoriteRepo, progressRepo)
                val observeDetail = ObserveBookDetailUseCase(bookRepo, favoriteRepo, progressRepo)
                val toggleFavorite = ToggleFavoriteBookUseCase(favoriteRepo, bookRepo) { 400L }
                var clock = 500L
                val continueReading = ContinueReadingBookUseCase(bookRepo, progressRepo) { ++clock }

                val published = observeCatalog(sofiId, filterFlow).first().books
                faroBookId = published.first { it.book.title == "El Faro de las Estrellas" }.book.id
                relojBookId = published.first { it.book.title == "El Misterio del Reloj de Arena" }.book.id

                // Sofi agrega dos favoritos y luego quita uno
                assertTrue(toggleFavorite(sofiId, faroBookId).getOrThrow())
                assertTrue(toggleFavorite(sofiId, relojBookId).getOrThrow())
                assertFalse(toggleFavorite(sofiId, relojBookId).getOrThrow())

                val sofiFavs = observeCatalog(sofiId, MutableStateFlow(LibraryFilter(section = LibrarySection.FAVORITES)))
                    .first()
                    .books
                assertEquals(listOf("El Faro de las Estrellas"), sofiFavs.map { it.book.title })

                // Sofi inicia una lectura (se guarda capítulo y progreso)
                val firstRead = continueReading(sofiId, faroBookId).getOrThrow()
                assertFalse(firstRead.wasAlreadyStarted)
                assertNotNull(firstRead.chapter)
                assertEquals(10.0, firstRead.progress.progressPercent)

                // Simular avance previo guardado y retomarlo con Continuar lectura
                val faroChapters = bookRepo.getChaptersByBook(faroBookId)
                progressRepo.upsert(
                    ReadingProgress(
                        profileId = sofiId,
                        bookId = faroBookId,
                        currentChapterId = faroChapters.last().id,
                        progressPercent = 65.0,
                        readingSeconds = 180L,
                        isCompleted = false,
                        lastReadAt = 600L,
                    ),
                )
                val resumed = continueReading(sofiId, faroBookId).getOrThrow()
                assertTrue(resumed.wasAlreadyStarted)
                assertEquals(faroChapters.last().id, resumed.chapter?.id)
                assertEquals(65.0, resumed.progress.progressPercent)

                val sofiDetail = observeDetail(sofiId, faroBookId).first()
                assertNotNull(sofiDetail)
                assertTrue(sofiDetail.isFavorite)
                assertEquals(65.0, sofiDetail.readingProgress?.progressPercent)

                // Cambiar de perfil a Mateo: sus favoritos y lecturas recientes deben ser independientes
                SelectChildProfileUseCase(profileRepo) { 700L }.invoke(mateoId).getOrThrow()
                val mateoInitial = observeCatalog(mateoId, filterFlow).first()
                assertTrue(mateoInitial.favoriteBooks.isEmpty())
                assertTrue(mateoInitial.recentBooks.isEmpty())

                // Mateo marca un libro diferente como favorito e inicia otra lectura
                assertTrue(toggleFavorite(mateoId, relojBookId).getOrThrow())
                continueReading(mateoId, relojBookId).getOrThrow()
            }

            // Sesión 2: cerrar y volver a abrir la base de datos y comprobar persistencia e independencia
            openFileDriver(dbFile.absolutePath, createSchema = false).use { driver2 ->
                val db = NovaLectoDatabaseFactory.create(driver2)
                val profileRepo = ChildProfileRepositoryImpl(db, testDispatchers)
                val bookRepo = BookRepositoryImpl(db, testDispatchers)
                val favoriteRepo = FavoriteBookRepositoryImpl(db, testDispatchers)
                val progressRepo = ReadingProgressRepositoryImpl(db, testDispatchers)

                val observeCatalog = ObserveLibraryCatalogUseCase(bookRepo, favoriteRepo, progressRepo)
                val observeDetail = ObserveBookDetailUseCase(bookRepo, favoriteRepo, progressRepo)
                val continueReading = ContinueReadingBookUseCase(bookRepo, progressRepo) { 900L }

                assertEquals(mateoId, profileRepo.observeActiveProfile().first()?.id)

                val sofiAfterRestart = observeCatalog(sofiId, MutableStateFlow(LibraryFilter())).first()
                assertEquals(6, sofiAfterRestart.totalPublishedCount)
                assertEquals(listOf(faroBookId), sofiAfterRestart.favoriteBooks.map { it.book.id })
                assertEquals(listOf(faroBookId), sofiAfterRestart.recentBooks.map { it.book.id })
                assertEquals(65.0, sofiAfterRestart.recentBooks.first().readingProgress?.progressPercent)

                val mateoAfterRestart = observeCatalog(mateoId, MutableStateFlow(LibraryFilter())).first()
                assertEquals(listOf(relojBookId), mateoAfterRestart.favoriteBooks.map { it.book.id })
                assertEquals(listOf(relojBookId), mateoAfterRestart.recentBooks.map { it.book.id })
                assertEquals(10.0, mateoAfterRestart.recentBooks.first().readingProgress?.progressPercent)

                // Al continuar una lectura anterior tras reiniciar, conserva el capítulo y el progreso de Sofi
                val resumedAfterRestart = continueReading(sofiId, faroBookId).getOrThrow()
                assertTrue(resumedAfterRestart.wasAlreadyStarted)
                assertEquals(65.0, resumedAfterRestart.progress.progressPercent)
                assertEquals(2, resumedAfterRestart.chapter?.chapterNumber)

                val mateoDetailFaro = observeDetail(mateoId, faroBookId).first()
                assertNotNull(mateoDetailFaro)
                assertFalse(mateoDetailFaro.isFavorite)
                assertNull(mateoDetailFaro.readingProgress)
            }
        } finally {
            dbFile.delete()
        }
    }
}
