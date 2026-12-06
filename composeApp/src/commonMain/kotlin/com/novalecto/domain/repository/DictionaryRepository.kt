package com.novalecto.domain.repository

import com.novalecto.domain.model.DictionaryEntry
import com.novalecto.domain.model.SavedWord
import kotlinx.coroutines.flow.Flow

interface DictionaryRepository {
    suspend fun countEntries(): Long
    suspend fun insertEntries(entries: List<DictionaryEntry>)
    suspend fun findByNormalizedWord(normalizedWord: String): DictionaryEntry?

    fun observeSavedWords(profileId: Long): Flow<List<SavedWord>>
    fun isWordSaved(profileId: Long, normalizedWord: String): Flow<Boolean>
    suspend fun saveWord(savedWord: SavedWord)
    suspend fun removeSavedWord(profileId: Long, normalizedWord: String)
}
