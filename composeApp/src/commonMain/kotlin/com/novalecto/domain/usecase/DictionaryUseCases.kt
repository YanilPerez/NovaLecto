package com.novalecto.domain.usecase

import com.novalecto.core.time.currentTimeMillis
import com.novalecto.domain.model.DefaultDictionaryCatalog
import com.novalecto.domain.model.DictionaryEntry
import com.novalecto.domain.model.SavedWord
import com.novalecto.domain.model.SpanishWordNormalizer
import com.novalecto.domain.model.WordLookupResult
import com.novalecto.domain.repository.DictionaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf

/**
 * Siembra el diccionario local infantil en SQLDelight cuando aún está vacío o faltan entradas base.
 */
class EnsureLocalDictionaryUseCase(
    private val dictionaryRepository: DictionaryRepository,
    private val timeProvider: () -> Long = { currentTimeMillis() },
) {
    suspend operator fun invoke() {
        val defaults = DefaultDictionaryCatalog.createEntries(timeProvider())
        if (dictionaryRepository.countEntries() < defaults.size.toLong()) {
            dictionaryRepository.insertEntries(defaults)
        }
    }
}

/**
 * Consulta una palabra seleccionada durante la lectura en el diccionario local de SQLDelight.
 */
class LookupDictionaryWordUseCase(
    private val dictionaryRepository: DictionaryRepository,
) {
    suspend operator fun invoke(
        profileId: Long,
        rawWord: String,
    ): WordLookupResult? {
        val cleaned = SpanishWordNormalizer.cleanToken(rawWord)
        val normalized = SpanishWordNormalizer.normalize(cleaned)
        if (cleaned.isEmpty() || normalized.isEmpty()) return null

        var matchedEntry: DictionaryEntry? = null
        for (candidate in SpanishWordNormalizer.lookupCandidates(cleaned)) {
            matchedEntry = dictionaryRepository.findByNormalizedWord(candidate)
            if (matchedEntry != null) break
        }

        val key = matchedEntry?.normalizedWord ?: normalized
        val isSaved = if (profileId > 0L) {
            dictionaryRepository.isWordSaved(profileId, key).first()
        } else {
            false
        }

        return WordLookupResult(
            selectedWord = matchedEntry?.word ?: cleaned,
            normalizedWord = key,
            entry = matchedEntry,
            isSaved = isSaved,
        )
    }
}

/**
 * Guarda o elimina una palabra de la lista de palabras favoritas del perfil infantil activo.
 * Retorna `true` si quedó guardada o `false` si fue eliminada.
 */
class ToggleSavedWordUseCase(
    private val dictionaryRepository: DictionaryRepository,
    private val timeProvider: () -> Long = { currentTimeMillis() },
) {
    suspend operator fun invoke(
        profileId: Long,
        lookupResult: WordLookupResult,
        bookId: Long? = null,
    ): Result<Boolean> {
        if (profileId <= 0L) {
            return Result.failure(IllegalArgumentException("Perfil infantil inválido."))
        }
        val key = lookupResult.normalizedWord
        if (key.isBlank()) {
            return Result.failure(IllegalArgumentException("Palabra inválida."))
        }

        val currentlySaved = dictionaryRepository.isWordSaved(profileId, key).first()
        return if (currentlySaved) {
            dictionaryRepository.removeSavedWord(profileId, key)
            Result.success(false)
        } else {
            val entry = lookupResult.entry
            dictionaryRepository.saveWord(
                SavedWord(
                    profileId = profileId,
                    normalizedWord = key,
                    displayWord = entry?.word ?: lookupResult.selectedWord,
                    partOfSpeech = entry?.partOfSpeech,
                    definition = entry?.definition,
                    exampleSentence = entry?.exampleSentence,
                    bookId = bookId,
                    savedAt = timeProvider(),
                ),
            )
            Result.success(true)
        }
    }
}

/**
 * Observa las palabras guardadas pertenecientes exclusivamente al [profileId] activo.
 */
class ObserveSavedWordsUseCase(
    private val dictionaryRepository: DictionaryRepository,
) {
    operator fun invoke(profileId: Long): Flow<List<SavedWord>> {
        if (profileId <= 0L) return flowOf(emptyList())
        return dictionaryRepository.observeSavedWords(profileId)
    }
}

/**
 * Elimina una palabra guardada por clave normalizada para el perfil activo.
 */
class RemoveSavedWordUseCase(
    private val dictionaryRepository: DictionaryRepository,
) {
    suspend operator fun invoke(profileId: Long, normalizedWord: String) {
        if (profileId <= 0L || normalizedWord.isBlank()) return
        dictionaryRepository.removeSavedWord(profileId, normalizedWord)
    }
}
