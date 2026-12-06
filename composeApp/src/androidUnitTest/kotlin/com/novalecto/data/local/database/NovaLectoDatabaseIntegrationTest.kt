package com.novalecto.data.local.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.novalecto.core.dispatcher.AppDispatchers
import com.novalecto.data.local.db.NovaLectoDatabase
import com.novalecto.data.local.security.Pbkdf2PinHasher
import com.novalecto.data.repository.AdministratorRepositoryImpl
import com.novalecto.data.repository.AvatarRepositoryImpl
import com.novalecto.data.repository.BookRepositoryImpl
import com.novalecto.data.repository.ChildProfileRepositoryImpl
import com.novalecto.data.repository.FavoriteBookRepositoryImpl
import com.novalecto.data.repository.ReadingProgressRepositoryImpl
import com.novalecto.domain.model.Avatar
import com.novalecto.domain.model.Book
import com.novalecto.domain.model.BookAgeGroup
import com.novalecto.domain.model.BookChapter
import com.novalecto.domain.model.BookDifficulty
import com.novalecto.domain.model.BookGenre
import com.novalecto.domain.model.BookLength
import com.novalecto.domain.model.ChildProfile
import com.novalecto.domain.model.ContentBlock
import com.novalecto.domain.model.ContentBlockType
import com.novalecto.domain.model.PublicationStatus
import com.novalecto.domain.model.ReadingProgress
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

class NovaLectoDatabaseIntegrationTest {

    private val testDispatchers = object : AppDispatchers {
        override val main: CoroutineDispatcher = Dispatchers.Unconfined
        override val io: CoroutineDispatcher = Dispatchers.Unconfined
        override val default: CoroutineDispatcher = Dispatchers.Unconfined
    }

    private fun createDriver(url: String = JdbcSqliteDriver.IN_MEMORY, createSchema: Boolean = true): SqlDriver {
        val properties = Properties().apply {
            put("foreign_keys", "true")
        }
        val driver = JdbcSqliteDriver(url = url, properties = properties)
        if (createSchema) {
            NovaLectoDatabase.Schema.create(driver)
        }
        return driver
    }

    @Test
    fun administratorCrudStoresHashedPinAndUpdatesSafely() = runBlocking {
        val driver = createDriver()
        driver.use {
            val db = NovaLectoDatabaseFactory.create(it)
            val repo = AdministratorRepositoryImpl(db, testDispatchers)
            val hasher = Pbkdf2PinHasher()

            assertFalse(repo.exists())
            assertNull(repo.get())

            val initialSecret = hasher.hash("4821")
            val created = repo.save(
                pinHash = initialSecret.hash,
                pinSalt = initialSecret.salt,
                hashAlgorithm = initialSecret.algorithm,
                timestamp = 1_000L,
            )

            assertTrue(repo.exists())
            assertEquals(1L, created.id)
            assertTrue(hasher.verify("4821", created.pinHash, created.pinSalt))

            val updatedSecret = hasher.hash("7593")
            repo.updatePin(
                pinHash = updatedSecret.hash,
                pinSalt = updatedSecret.salt,
                hashAlgorithm = updatedSecret.algorithm,
                updatedAt = 2_000L,
            )

            val reloaded = repo.get()
            assertNotNull(reloaded)
            assertFalse(hasher.verify("4821", reloaded.pinHash, reloaded.pinSalt))
            assertTrue(hasher.verify("7593", reloaded.pinHash, reloaded.pinSalt))

            repo.delete()
            assertFalse(repo.exists())
        }
    }

    @Test
    fun avatarAndChildProfileCrudSupportsActiveSwitchAndSetNullOnAvatarDelete() = runBlocking {
        val driver = createDriver()
        driver.use {
            val db = NovaLectoDatabaseFactory.create(it)
            val adminRepo = AdministratorRepositoryImpl(db, testDispatchers)
            val avatarRepo = AvatarRepositoryImpl(db, testDispatchers)
            val profileRepo = ChildProfileRepositoryImpl(db, testDispatchers)
            val hasher = Pbkdf2PinHasher()
            val secret = hasher.hash("1234")
            adminRepo.save(secret.hash, secret.salt, secret.algorithm, 100L)

            val owlId = avatarRepo.insert(
                Avatar(code = "owl", displayName = "Búho Lector", assetKey = "avatar_owl", sortOrder = 1),
            )
            val foxId = avatarRepo.insert(
                Avatar(code = "fox", displayName = "Zorro Explorador", assetKey = "avatar_fox", sortOrder = 2),
            )
            assertEquals(2, avatarRepo.observeAll().first().size)

            val p1Id = profileRepo.insert(
                ChildProfile(
                    nickname = "Sofi",
                    age = 9,
                    avatarId = owlId,
                    isActive = true,
                    createdAt = 200L,
                    updatedAt = 200L,
                ),
            )
            val p2Id = profileRepo.insert(
                ChildProfile(
                    nickname = "Mateo",
                    age = 11,
                    avatarId = foxId,
                    isActive = false,
                    createdAt = 300L,
                    updatedAt = 300L,
                ),
            )

            assertEquals(p1Id, profileRepo.observeActiveProfile().first()?.id)

            profileRepo.setActiveProfile(p2Id, updatedAt = 400L)
            assertEquals(p2Id, profileRepo.observeActiveProfile().first()?.id)

            profileRepo.updatePreferredFontSize(p2Id, fontSizeSp = 22, updatedAt = 450L)
            assertEquals(22, profileRepo.getById(p2Id)?.preferredFontSizeSp)

            // Al eliminar el avatar, el perfil permanece con avatarId = null (ON DELETE SET NULL)
            avatarRepo.deleteById(owlId)
            val sofiAfterAvatarDelete = profileRepo.getById(p1Id)
            assertNotNull(sofiAfterAvatarDelete)
            assertNull(sofiAfterAvatarDelete.avatarId)

            profileRepo.deleteById(p1Id)
            assertEquals(1, profileRepo.observeAll().first().size)
        }
    }

    @Test
    fun bookChaptersBlocksProgressFavoritesAndCascadeDeleteWorkCorrectly() = runBlocking {
        val driver = createDriver()
        driver.use {
            val db = NovaLectoDatabaseFactory.create(it)
            val adminRepo = AdministratorRepositoryImpl(db, testDispatchers)
            val profileRepo = ChildProfileRepositoryImpl(db, testDispatchers)
            val bookRepo = BookRepositoryImpl(db, testDispatchers)
            val progressRepo = ReadingProgressRepositoryImpl(db, testDispatchers)
            val favoriteRepo = FavoriteBookRepositoryImpl(db, testDispatchers)

            val secret = Pbkdf2PinHasher().hash("1111")
            adminRepo.save(secret.hash, secret.salt, secret.algorithm, 10L)
            val profileId = profileRepo.insert(
                ChildProfile(nickname = "Leo", age = 10, createdAt = 20L, updatedAt = 20L),
            )

            val bookId = bookRepo.insertBook(
                Book(
                    title = "El Faro de las Estrellas",
                    description = "Una aventura nocturna en la biblioteca.",
                    author = "Autor Demo",
                    ageGroup = BookAgeGroup.AGE_8_9,
                    genre = BookGenre.FANTASY,
                    difficulty = BookDifficulty.EASY,
                    lengthCategory = BookLength.SHORT,
                    createdAt = 30L,
                    updatedAt = 30L,
                ),
            )

            // Como borrador no debe aparecer en publicados
            assertTrue(bookRepo.observePublishedBooks().first().isEmpty())

            bookRepo.updatePublicationStatus(
                bookId = bookId,
                status = PublicationStatus.PUBLISHED,
                isReviewed = true,
                updatedAt = 40L,
            )
            assertEquals(1, bookRepo.observePublishedBooks().first().size)
            assertEquals(1, bookRepo.searchPublishedByTitle("Estrellas").first().size)

            val chapterId = bookRepo.insertChapter(
                BookChapter(bookId = bookId, chapterNumber = 1, title = "Capítulo 1: La puerta"),
            )
            val block1Id = bookRepo.insertBlock(
                ContentBlock(
                    chapterId = chapterId,
                    blockOrder = 1,
                    blockType = ContentBlockType.TEXT,
                    textContent = "En lo alto de la colina brillaba un faro.",
                ),
            )
            bookRepo.insertBlock(
                ContentBlock(
                    chapterId = chapterId,
                    blockOrder = 2,
                    blockType = ContentBlockType.IMAGE,
                    imagePath = "illustrations/faro_1.png",
                    caption = "El faro iluminando el bosque",
                ),
            )
            assertEquals(2, bookRepo.getBlocksByChapter(chapterId).size)

            progressRepo.upsert(
                ReadingProgress(
                    profileId = profileId,
                    bookId = bookId,
                    currentChapterId = chapterId,
                    currentBlockId = block1Id,
                    progressPercent = 45.0,
                    readingSeconds = 120L,
                    lastReadAt = 50L,
                ),
            )
            assertEquals(45.0, progressRepo.getByProfileAndBook(profileId, bookId)?.progressPercent)

            progressRepo.markCompleted(profileId, bookId, completedAt = 60L)
            val completed = progressRepo.getByProfileAndBook(profileId, bookId)
            assertNotNull(completed)
            assertTrue(completed.isCompleted)
            assertEquals(100.0, completed.progressPercent)

            favoriteRepo.addFavorite(profileId, bookId, addedAt = 70L)
            assertTrue(favoriteRepo.isFavorite(profileId, bookId).first())
            assertEquals(1, favoriteRepo.observeFavoriteBooks(profileId).first().size)

            // Al eliminar el libro, deben eliminarse capítulos, bloques, progreso y favoritos en cascada
            bookRepo.deleteBookById(bookId)
            assertTrue(bookRepo.getChaptersByBook(bookId).isEmpty())
            assertTrue(bookRepo.getBlocksByChapter(chapterId).isEmpty())
            assertNull(progressRepo.getByProfileAndBook(profileId, bookId))
            assertFalse(favoriteRepo.isFavorite(profileId, bookId).first())
        }
    }

    @Test
    fun fileBackedDatabasePersistsAllDataAfterClosingAndReopening() = runBlocking {
        val tempDbFile = Files.createTempFile("novalecto-persistence-", ".db").toFile()
        val jdbcUrl = "jdbc:sqlite:${tempDbFile.absolutePath}"
        val hasher = Pbkdf2PinHasher()

        try {
            // Primera sesión: crear esquema y guardar datos
            createDriver(url = jdbcUrl, createSchema = true).use { firstDriver ->
                val db1 = NovaLectoDatabaseFactory.create(firstDriver)
                val adminRepo = AdministratorRepositoryImpl(db1, testDispatchers)
                val avatarRepo = AvatarRepositoryImpl(db1, testDispatchers)
                val profileRepo = ChildProfileRepositoryImpl(db1, testDispatchers)
                val bookRepo = BookRepositoryImpl(db1, testDispatchers)
                val progressRepo = ReadingProgressRepositoryImpl(db1, testDispatchers)
                val favoriteRepo = FavoriteBookRepositoryImpl(db1, testDispatchers)

                val secret = hasher.hash("5599")
                adminRepo.save(secret.hash, secret.salt, secret.algorithm, 100L)
                val avatarId = avatarRepo.insert(
                    Avatar(code = "star_cat", displayName = "Gato Estelar", assetKey = "avatar_cat", sortOrder = 1),
                )
                val profileId = profileRepo.insert(
                    ChildProfile(
                        nickname = "Valen",
                        age = 12,
                        avatarId = avatarId,
                        isActive = true,
                        createdAt = 110L,
                        updatedAt = 110L,
                    ),
                )
                val bookId = bookRepo.insertBook(
                    Book(
                        title = "Crónicas del Mapa Dorado",
                        description = "Historia persistente de prueba.",
                        author = "Equipo NovaLecto",
                        ageGroup = BookAgeGroup.AGE_10_11,
                        genre = BookGenre.ADVENTURE,
                        difficulty = BookDifficulty.MEDIUM,
                        lengthCategory = BookLength.LONG,
                        publicationStatus = PublicationStatus.PUBLISHED,
                        isReviewed = true,
                        createdAt = 120L,
                        updatedAt = 120L,
                    ),
                )
                val chapterId = bookRepo.insertChapter(
                    BookChapter(bookId = bookId, chapterNumber = 1, title = "El inicio"),
                )
                val blockId = bookRepo.insertBlock(
                    ContentBlock(
                        chapterId = chapterId,
                        blockOrder = 1,
                        blockType = ContentBlockType.TEXT,
                        textContent = "Todo comenzó en una tarde lluviosa.",
                    ),
                )
                progressRepo.upsert(
                    ReadingProgress(
                        profileId = profileId,
                        bookId = bookId,
                        currentChapterId = chapterId,
                        currentBlockId = blockId,
                        progressPercent = 25.0,
                        readingSeconds = 60L,
                        lastReadAt = 130L,
                    ),
                )
                favoriteRepo.addFavorite(profileId, bookId, addedAt = 140L)
            }

            // Segunda sesión: reabrir sin recrear el esquema (simula reinicio de la app)
            createDriver(url = jdbcUrl, createSchema = false).use { reopenedDriver ->
                val db2 = NovaLectoDatabaseFactory.create(reopenedDriver)
                val adminRepo = AdministratorRepositoryImpl(db2, testDispatchers)
                val profileRepo = ChildProfileRepositoryImpl(db2, testDispatchers)
                val bookRepo = BookRepositoryImpl(db2, testDispatchers)
                val progressRepo = ReadingProgressRepositoryImpl(db2, testDispatchers)
                val favoriteRepo = FavoriteBookRepositoryImpl(db2, testDispatchers)

                val admin = adminRepo.get()
                assertNotNull(admin)
                assertTrue(hasher.verify("5599", admin.pinHash, admin.pinSalt))

                val activeProfile = profileRepo.observeActiveProfile().first()
                assertNotNull(activeProfile)
                assertEquals("Valen", activeProfile.nickname)

                val books = bookRepo.observePublishedBooks().first()
                assertEquals(1, books.size)
                val book = books.first()
                assertEquals("Crónicas del Mapa Dorado", book.title)

                val chapters = bookRepo.getChaptersByBook(book.id)
                assertEquals(1, chapters.size)
                assertEquals(1, bookRepo.getBlocksByChapter(chapters.first().id).size)

                val savedProgress = progressRepo.getByProfileAndBook(activeProfile.id, book.id)
                assertEquals(25.0, savedProgress?.progressPercent)
                assertTrue(favoriteRepo.isFavorite(activeProfile.id, book.id).first())
            }
        } finally {
            tempDbFile.delete()
        }
    }
}
