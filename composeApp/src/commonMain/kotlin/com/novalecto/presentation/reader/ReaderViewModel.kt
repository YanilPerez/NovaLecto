package com.novalecto.presentation.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novalecto.domain.model.Book
import com.novalecto.domain.model.ChapterWithBlocks
import com.novalecto.domain.model.ReadingProgressCalculator
import com.novalecto.domain.model.SavedWord
import com.novalecto.domain.model.WordLookupResult
import com.novalecto.domain.usecase.EnsureDemoLibraryUseCase
import com.novalecto.domain.usecase.EnsureLocalDictionaryUseCase
import com.novalecto.domain.usecase.LookupDictionaryWordUseCase
import com.novalecto.domain.usecase.MarkBookCompletedUseCase
import com.novalecto.domain.usecase.ObserveSavedWordsUseCase
import com.novalecto.domain.usecase.OpenBookForReadingUseCase
import com.novalecto.domain.usecase.RemoveSavedWordUseCase
import com.novalecto.domain.usecase.SaveReadingPositionUseCase
import com.novalecto.domain.usecase.ToggleSavedWordUseCase
import com.novalecto.domain.usecase.UpdateReadingFontSizeUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReaderUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val book: Book? = null,
    val chapters: List<ChapterWithBlocks> = emptyList(),
    val currentChapterIndex: Int = 0,
    val currentBlockId: Long? = null,
    val scrollToBlockId: Long? = null,
    val fontSizeSp: Int = ReadingProgressCalculator.DEFAULT_FONT_SIZE_SP,
    val progressPercent: Double = 0.0,
    val isCompleted: Boolean = false,
    val justCompletedBanner: Boolean = false,
    val selectedBlockIdForHighlight: Long? = null,
    val selectedWordRange: IntRange? = null,
    val lookupResult: WordLookupResult? = null,
    val savedWords: List<SavedWord> = emptyList(),
    val showSavedWordsDialog: Boolean = false,
    val statusMessage: String? = null,
) {
    val activeChapter: ChapterWithBlocks?
        get() = chapters.getOrNull(currentChapterIndex)

    val canGoPrevious: Boolean
        get() = currentChapterIndex > 0

    val isLastChapter: Boolean
        get() = chapters.isNotEmpty() && currentChapterIndex >= chapters.lastIndex
}

class ReaderViewModel(
    private val profileId: Long,
    private val bookId: Long,
    private val ensureDemoLibraryUseCase: EnsureDemoLibraryUseCase,
    private val ensureLocalDictionaryUseCase: EnsureLocalDictionaryUseCase,
    private val openBookForReadingUseCase: OpenBookForReadingUseCase,
    private val saveReadingPositionUseCase: SaveReadingPositionUseCase,
    private val markBookCompletedUseCase: MarkBookCompletedUseCase,
    private val updateReadingFontSizeUseCase: UpdateReadingFontSizeUseCase,
    private val lookupDictionaryWordUseCase: LookupDictionaryWordUseCase,
    private val toggleSavedWordUseCase: ToggleSavedWordUseCase,
    private val observeSavedWordsUseCase: ObserveSavedWordsUseCase,
    private val removeSavedWordUseCase: RemoveSavedWordUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeSavedWordsUseCase(profileId).collect { saved ->
                _uiState.update { state ->
                    val currentLookup = state.lookupResult
                    val updatedLookup = if (currentLookup != null) {
                        currentLookup.copy(
                            isSaved = saved.any { it.normalizedWord == currentLookup.normalizedWord },
                        )
                    } else {
                        null
                    }
                    state.copy(savedWords = saved, lookupResult = updatedLookup)
                }
            }
        }

        viewModelScope.launch {
            ensureDemoLibraryUseCase()
            ensureLocalDictionaryUseCase()
            openBookForReadingUseCase(profileId, bookId)
                .onSuccess { session ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage = null,
                            book = session.book,
                            chapters = session.chapters,
                            currentChapterIndex = session.initialChapterIndex,
                            currentBlockId = session.initialBlockId,
                            scrollToBlockId = session.initialBlockId,
                            fontSizeSp = session.preferences.fontSizeSp,
                            progressPercent = session.progress?.progressPercent ?: 0.0,
                            isCompleted = session.progress?.isCompleted == true,
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "No se pudo abrir el libro.",
                        )
                    }
                }
        }
    }

    fun increaseFontSize() {
        changeFontSize(_uiState.value.fontSizeSp + ReadingProgressCalculator.FONT_STEP_SP)
    }

    fun decreaseFontSize() {
        changeFontSize(_uiState.value.fontSizeSp - ReadingProgressCalculator.FONT_STEP_SP)
    }

    private fun changeFontSize(requestedSizeSp: Int) {
        val clamped = ReadingProgressCalculator.clampFontSize(requestedSizeSp)
        if (clamped == _uiState.value.fontSizeSp) return
        _uiState.update { it.copy(fontSizeSp = clamped) }
        viewModelScope.launch {
            updateReadingFontSizeUseCase(profileId, clamped)
        }
    }

    fun goToPreviousChapter() {
        val state = _uiState.value
        if (!state.canGoPrevious) return
        navigateToChapter(state.currentChapterIndex - 1)
    }

    fun goToNextChapterOrComplete() {
        val state = _uiState.value
        if (state.chapters.isEmpty()) return
        if (!state.isLastChapter) {
            navigateToChapter(state.currentChapterIndex + 1)
        } else {
            val lastChapter = state.activeChapter ?: return
            val lastBlockId = lastChapter.blocks.lastOrNull()?.id
            viewModelScope.launch {
                val completed = markBookCompletedUseCase(
                    profileId = profileId,
                    bookId = bookId,
                    lastChapterId = lastChapter.chapter.id,
                    lastBlockId = lastBlockId,
                )
                _uiState.update { current ->
                    current.copy(
                        currentBlockId = lastBlockId ?: current.currentBlockId,
                        progressPercent = completed?.progressPercent ?: 100.0,
                        isCompleted = true,
                        justCompletedBanner = true,
                        statusMessage = "¡Has terminado este libro!",
                    )
                }
            }
        }
    }

    private fun navigateToChapter(targetIndex: Int) {
        val state = _uiState.value
        val safeIndex = targetIndex.coerceIn(0, state.chapters.lastIndex)
        val firstBlockId = state.chapters[safeIndex].blocks.firstOrNull()?.id

        _uiState.update { current ->
            current.copy(
                currentChapterIndex = safeIndex,
                currentBlockId = firstBlockId,
                scrollToBlockId = firstBlockId,
                justCompletedBanner = false,
                selectedBlockIdForHighlight = null,
                selectedWordRange = null,
                lookupResult = null,
            )
        }

        persistReadingPosition(safeIndex, firstBlockId)
    }

    fun onVisibleBlockChanged(blockId: Long) {
        val state = _uiState.value
        if (state.isLoading || state.chapters.isEmpty() || state.currentBlockId == blockId) return
        _uiState.update { it.copy(currentBlockId = blockId) }
        persistReadingPosition(state.currentChapterIndex, blockId)
    }

    private fun persistReadingPosition(chapterIndex: Int, blockId: Long?) {
        val chapters = _uiState.value.chapters
        if (chapters.isEmpty()) return
        viewModelScope.launch {
            val saved = saveReadingPositionUseCase(
                profileId = profileId,
                bookId = bookId,
                chapters = chapters,
                chapterIndex = chapterIndex,
                blockId = blockId,
            )
            if (saved != null) {
                _uiState.update { current ->
                    current.copy(
                        progressPercent = saved.progressPercent,
                        isCompleted = saved.isCompleted,
                    )
                }
            }
        }
    }

    fun onScrollHandled() {
        _uiState.update { it.copy(scrollToBlockId = null) }
    }

    fun onWordSelected(blockId: Long, rawWord: String, range: IntRange) {
        viewModelScope.launch {
            val result = lookupDictionaryWordUseCase(profileId, rawWord) ?: return@launch
            _uiState.update {
                it.copy(
                    selectedBlockIdForHighlight = blockId,
                    selectedWordRange = range,
                    lookupResult = result,
                )
            }
        }
    }

    fun dismissDictionaryPopup() {
        _uiState.update {
            it.copy(
                selectedBlockIdForHighlight = null,
                selectedWordRange = null,
                lookupResult = null,
            )
        }
    }

    fun toggleSaveCurrentWord() {
        val lookup = _uiState.value.lookupResult ?: return
        viewModelScope.launch {
            toggleSavedWordUseCase(profileId, lookup, bookId)
                .onSuccess { saved ->
                    val message = if (saved) {
                        "\"${lookup.selectedWord}\" guardada en tus palabras."
                    } else {
                        "\"${lookup.selectedWord}\" quitada de tus palabras."
                    }
                    _uiState.update { current ->
                        current.copy(
                            lookupResult = current.lookupResult?.copy(isSaved = saved),
                            statusMessage = message,
                        )
                    }
                }
        }
    }

    fun openSavedWordsDialog() {
        _uiState.update { it.copy(showSavedWordsDialog = true) }
    }

    fun closeSavedWordsDialog() {
        _uiState.update { it.copy(showSavedWordsDialog = false) }
    }

    fun removeSavedWord(normalizedWord: String) {
        viewModelScope.launch {
            removeSavedWordUseCase(profileId, normalizedWord)
        }
    }

    fun dismissCompletionBanner() {
        _uiState.update { it.copy(justCompletedBanner = false) }
    }

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
