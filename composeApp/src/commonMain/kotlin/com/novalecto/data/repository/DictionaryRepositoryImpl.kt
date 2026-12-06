package com.novalecto.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import com.novalecto.core.dispatcher.AppDispatchers
import com.novalecto.data.local.db.NovaLectoDatabase
import com.novalecto.data.local.mapper.toDomain
import com.novalecto.domain.model.DictionaryEntry
import com.novalecto.domain.model.SavedWord
import com.novalecto.domain.repository.DictionaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class DictionaryRepositoryImpl(
    database: NovaLectoDatabase,
    private val dispatchers: AppDispatchers,
) : DictionaryRepository {

    private val entryQueries = database.dictionaryEntryQueries
    private val savedQueries = database.savedWordQueries

    override suspend fun countEntries(): Long = withContext(dispatchers.io) {
        entryQueries.countEntries().executeAsOne()
    }

    override suspend fun insertEntries(entries: List<DictionaryEntry>) = withContext(dispatchers.io) {
        entryQueries.transaction {
            entries.forEach { entry ->
                entryQueries.insertEntry(
                    word = entry.word,
                    normalizedWord = entry.normalizedWord,
                    partOfSpeech = entry.partOfSpeech,
                    definition = entry.definition,
                    exampleSentence = entry.exampleSentence,
                    createdAt = entry.createdAt,
                )
            }
        }
    }

    override suspend fun findByNormalizedWord(normalizedWord: String): DictionaryEntry? =
        withContext(dispatchers.io) {
            entryQueries.selectByNormalizedWord(normalizedWord).executeAsOneOrNull()?.toDomain()
        }

    override fun observeSavedWords(profileId: Long): Flow<List<SavedWord>> =
        savedQueries.selectSavedWordsByProfile(profileId)
            .asFlow()
            .mapToList(dispatchers.io)
            .map { rows -> rows.map { it.toDomain() } }

    override fun isWordSaved(profileId: Long, normalizedWord: String): Flow<Boolean> =
        savedQueries.isWordSaved(profileId, normalizedWord)
            .asFlow()
            .mapToOne(dispatchers.io)

    override suspend fun saveWord(savedWord: SavedWord) = withContext(dispatchers.io) {
        savedQueries.upsertSavedWord(
            profileId = savedWord.profileId,
            normalizedWord = savedWord.normalizedWord,
            displayWord = savedWord.displayWord,
            partOfSpeech = savedWord.partOfSpeech,
            definition = savedWord.definition,
            exampleSentence = savedWord.exampleSentence,
            bookId = savedWord.bookId,
            savedAt = savedWord.savedAt,
        )
    }

    override suspend fun removeSavedWord(profileId: Long, normalizedWord: String) =
        withContext(dispatchers.io) {
            savedQueries.deleteSavedWord(profileId, normalizedWord)
        }
}
