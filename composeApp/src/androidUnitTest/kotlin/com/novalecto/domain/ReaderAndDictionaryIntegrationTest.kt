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
import com.novalecto.data.repository.DictionaryRepositoryImpl
import com.novalecto.data.repository.ReadingProgressRepositoryImpl
import com.novalecto.domain.model.ContentBlockType
import com.novalecto.domain.security.AdminSessionManager
import com.novalecto.domain.usecase.AuthorizeAdminUseCase
import com.novalecto.domain.usecase.CompleteInitialSetupUseCase
import com.novalecto.domain.usecase.CreateChildProfileByAdminUseCase
import com.novalecto.domain.usecase.EnsureDefaultAvatarsUseCase
import com.novalecto.domain.usecase.EnsureDemoLibraryUseCase
import com.novalecto.domain.usecase.EnsureLocalDictionaryUseCase
import com.novalecto.domain.usecase.LookupDictionaryWordUseCase
import com.novalecto.domain.usecase.MarkBookCompletedUseCase
import com.novalecto.domain.usecase.ObserveSavedWordsUseCase
import com.novalecto.domain.usecase.OpenBookForReadingUseCase
import com.novalecto.domain.usecase.SaveReadingPositionUseCase
import com.novalecto.domain.usecase.ToggleSavedWordUseCase
import com.novalecto.domain.usecase.UpdateReadingFontSizeUseCase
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class ReaderAndDictionaryIntegrationTest {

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
    fun openBookChangeFontNavigateSectionsLookupSaveWordsAndRecoverProgressAcrossRestart() = runBlocking {
        val dbFile = Files.createTempFile("novalecto-reader-", ".db").toFile()
        val hasher = Pbkdf2PinHasher()
        val sofiId: Long
        val mateoId: Long
        val faroBookId: Long
        val savedChapter2Id: Long
        val savedBlockInChapter2Id: Long

        try {
            // Sesión 1: abrir libro, cambiar tamaño de letra, navegar secciones, consultar y guardar palabras
            openFileDriver(dbFile.absolutePath, createSchema = true).use { driver1 ->
                val db = NovaLectoDatabaseFactory.create(driver1)
                val adminRepo = AdministratorRepositoryImpl(db, testDispatchers)
                val avatarRepo = AvatarRepositoryImpl(db, testDispatchers)
                val profileRepo = ChildProfileRepositoryImpl(db, testDispatchers)
                val bookRepo = BookRepositoryImpl(db, testDispatchers)
                val progressRepo = ReadingProgressRepositoryImpl(db, testDispatchers)
                val dictionaryRepo = DictionaryRepositoryImpl(db, testDispatchers)
                val session = AdminSessionManager()

                val avatars = EnsureDefaultAvatarsUseCase(avatarRepo).invoke()
                val sofi = CompleteInitialSetupUseCase(adminRepo, profileRepo, hasher) { 100L }
                    .invoke("1234", "1234", "Sofi", 9, avatars.first().id)
                    .getOrThrow()
                sofiId = sofi.id

                AuthorizeAdminUseCase(adminRepo, hasher, session).invoke("1234").getOrThrow()
                val mateo = CreateChildProfileByAdminUseCase(profileRepo, session) { 150L }
                    .invoke("Mateo", 11, avatars.last().id)
                    .getOrThrow()
                mateoId = mateo.id

                EnsureDemoLibraryUseCase(bookRepo) { 200L }.invoke()
                EnsureLocalDictionaryUseCase(dictionaryRepo) { 250L }.invoke()

                val publishedBooks = bookRepo.observePublishedBooks().first()
                faroBookId = publishedBooks.first { it.title == "El Faro de las Estrellas" }.id

                var clock = 300L
                val openBook = OpenBookForReadingUseCase(bookRepo, progressRepo, profileRepo) { ++clock }
                val savePosition = SaveReadingPositionUseCase(progressRepo) { ++clock }
                val updateFontSize = UpdateReadingFontSizeUseCase(profileRepo) { ++clock }
                val lookupWord = LookupDictionaryWordUseCase(dictionaryRepo)
                val toggleSavedWord = ToggleSavedWordUseCase(dictionaryRepo) { ++clock }
                val observeSavedWords = ObserveSavedWordsUseCase(dictionaryRepo)

                // 1. Abrir libro y verificar capítulos y bloques (títulos, párrafos e ilustraciones)
                val opened = openBook(sofiId, faroBookId).getOrThrow()
                assertEquals(2, opened.chapters.size)
                assertTrue(opened.chapters[0].blocks.any { it.blockType == ContentBlockType.SUBTITLE })
                assertTrue(opened.chapters[0].blocks.any { it.blockType == ContentBlockType.TEXT })
                assertTrue(opened.chapters[0].blocks.any { it.blockType == ContentBlockType.IMAGE })
                assertEquals(18, opened.preferences.fontSizeSp)
                assertEquals(faroBookId, opened.preferences.lastOpenedBookId)

                // 2. Cambiar tamaño de letra (se guarda en preferencias del perfil Sofi)
                val newSize = updateFontSize(sofiId, 24).getOrThrow()
                assertEquals(24, newSize)

                // 3. Navegar a la segunda sección (capítulo 2) y avanzar hasta un bloque intermedio
                val chapter2 = opened.chapters[1]
                savedChapter2Id = chapter2.chapter.id
                savedBlockInChapter2Id = chapter2.blocks[2].id
                val midProgress = savePosition(
                    profileId = sofiId,
                    bookId = faroBookId,
                    chapters = opened.chapters,
                    chapterIndex = 1,
                    blockId = savedBlockInChapter2Id,
                )
                assertNotNull(midProgress)
                assertTrue(midProgress.progressPercent > 50.0)
                assertFalse(midProgress.isCompleted)

                // 4. Consultar palabra registrada (incluyendo plural en texto: "constelaciones")
                val found = lookupWord(sofiId, "constelaciones")
                assertNotNull(found)
                assertTrue(found.isRegistered)
                assertEquals("constelación", found.selectedWord)
                assertNotNull(found.entry?.definition)
                assertFalse(found.isSaved)

                // Consultar palabra aún no registrada
                val missing = lookupWord(sofiId, "extraterrestre")
                assertNotNull(missing)
                assertFalse(missing.isRegistered)
                assertNull(missing.entry)

                // 5. Guardar palabra para Sofi
                assertTrue(toggleSavedWord(sofiId, found, faroBookId).getOrThrow())
                assertEquals(listOf("constelación"), observeSavedWords(sofiId).first().map { it.displayWord })
                // Mateo mantiene sus palabras y tamaño de letra independientes
                assertTrue(observeSavedWords(mateoId).first().isEmpty())
                assertEquals(18, profileRepo.getById(mateoId)?.preferredFontSizeSp)
            }

            // Sesión 2: cerrar y volver a abrir la app y el libro -> recuperar posición, letra, libro y palabras
            openFileDriver(dbFile.absolutePath, createSchema = false).use { driver2 ->
                val db = NovaLectoDatabaseFactory.create(driver2)
                val profileRepo = ChildProfileRepositoryImpl(db, testDispatchers)
                val bookRepo = BookRepositoryImpl(db, testDispatchers)
                val progressRepo = ReadingProgressRepositoryImpl(db, testDispatchers)
                val dictionaryRepo = DictionaryRepositoryImpl(db, testDispatchers)

                val openBook = OpenBookForReadingUseCase(bookRepo, progressRepo, profileRepo) { 900L }
                val markCompleted = MarkBookCompletedUseCase(progressRepo) { 950L }
                val lookupWord = LookupDictionaryWordUseCase(dictionaryRepo)
                val observeSavedWords = ObserveSavedWordsUseCase(dictionaryRepo)

                val reopened = openBook(sofiId, faroBookId).getOrThrow()
                assertEquals(1, reopened.initialChapterIndex)
                assertEquals(savedChapter2Id, reopened.progress?.currentChapterId)
                assertEquals(savedBlockInChapter2Id, reopened.initialBlockId)
                assertEquals(24, reopened.preferences.fontSizeSp)
                assertEquals(faroBookId, reopened.preferences.lastOpenedBookId)
                assertTrue((reopened.progress?.progressPercent ?: 0.0) > 50.0)

                val savedLookup = lookupWord(sofiId, "constelaciones")
                assertNotNull(savedLookup)
                assertTrue(savedLookup.isSaved)
                assertEquals(1, observeSavedWords(sofiId).first().size)

                // Completar lectura en el último capítulo
                val lastChapter = reopened.chapters.last()
                val completed = markCompleted(
                    profileId = sofiId,
                    bookId = faroBookId,
                    lastChapterId = lastChapter.chapter.id,
                    lastBlockId = lastChapter.blocks.last().id,
                )
                assertNotNull(completed)
                assertTrue(completed.isCompleted)
                assertEquals(100.0, completed.progressPercent)
            }
        } finally {
            dbFile.delete()
        }
    }
}
