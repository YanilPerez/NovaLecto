package com.novalecto.domain.model

data class DictionaryEntry(
    val id: Long = 0L,
    val word: String,
    val normalizedWord: String,
    val partOfSpeech: String,
    val definition: String,
    val exampleSentence: String,
    val createdAt: Long,
)

data class SavedWord(
    val profileId: Long,
    val normalizedWord: String,
    val displayWord: String,
    val partOfSpeech: String? = null,
    val definition: String? = null,
    val exampleSentence: String? = null,
    val bookId: Long? = null,
    val savedAt: Long,
)

data class WordLookupResult(
    val selectedWord: String,
    val normalizedWord: String,
    val entry: DictionaryEntry?,
    val isSaved: Boolean,
) {
    val isRegistered: Boolean
        get() = entry != null
}

object SpanishWordNormalizer {
    fun cleanToken(raw: String): String =
        raw.trim { !it.isLetter() }

    fun normalize(raw: String): String = buildString(raw.length) {
        cleanToken(raw).lowercase().forEach { ch ->
            append(
                when (ch) {
                    'á', 'à', 'ä', 'â' -> 'a'
                    'é', 'è', 'ë', 'ê' -> 'e'
                    'í', 'ì', 'ï', 'î' -> 'i'
                    'ó', 'ò', 'ö', 'ô' -> 'o'
                    'ú', 'ù', 'ü', 'û' -> 'u'
                    else -> ch
                },
            )
        }
    }

    /**
     * Genera formas candidatas para flexiones frecuentes en español (plurales y género)
     * manteniendo siempre primero la forma exacta normalizada.
     */
    fun lookupCandidates(raw: String): List<String> {
        val base = normalize(raw)
        if (base.isEmpty()) return emptyList()

        val candidates = linkedSetOf(base)
        if (base.endsWith("ces") && base.length > 4) {
            candidates.add(base.dropLast(3) + "z")
        }
        if (base.endsWith("es") && base.length > 4) {
            candidates.add(base.dropLast(2))
        }
        if (base.endsWith("s") && base.length > 3) {
            val singular = base.dropLast(1)
            candidates.add(singular)
            if (singular.endsWith("a")) {
                candidates.add(singular.dropLast(1) + "o")
            }
        }
        if (base.endsWith("a") && base.length > 3) {
            candidates.add(base.dropLast(1) + "o")
        }
        return candidates.toList()
    }
}
