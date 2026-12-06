package com.novalecto.presentation.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novalecto.domain.model.BookAgeGroup
import com.novalecto.domain.model.BookDifficulty
import com.novalecto.domain.model.BookGenre
import com.novalecto.domain.model.LibraryBookItem
import com.novalecto.domain.model.LibraryFilter
import com.novalecto.domain.model.LibrarySection
import com.novalecto.domain.model.ResumeReadingResult
import com.novalecto.domain.model.SavedWord
import com.novalecto.domain.repository.ChildProfileRepository
import com.novalecto.domain.usecase.ContinueReadingBookUseCase
import com.novalecto.domain.usecase.EnsureDemoLibraryUseCase
import com.novalecto.domain.usecase.ObserveLibraryCatalogUseCase
import com.novalecto.domain.usecase.ObserveSavedWordsUseCase
import com.novalecto.domain.usecase.RemoveSavedWordUseCase
import com.novalecto.domain.usecase.ToggleFavoriteBookUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LibraryUiState(
    val isLoading: Boolean = true,
    val profileAvailable: Boolean = true,
    val profileName: String = "",
    val profileAge: Int = 8,
    val filter: LibraryFilter = LibraryFilter(),
    val books: List<LibraryBookItem> = emptyList(),
    val favoriteBooks: List<LibraryBookItem> = emptyList(),
    val recentBooks: List<LibraryBookItem> = emptyList(),
    val savedWords: List<SavedWord> = emptyList(),
    val showSavedWordsDialog: Boolean = false,
    val totalPublishedCount: Int = 0,
    val resumePreview: ResumeReadingResult? = null,
    val statusMessage: String? = null,
)

class LibraryViewModel(
    private val profileId: Long,
    private val childProfileRepository: ChildProfileRepository,
    private val ensureDemoLibraryUseCase: EnsureDemoLibraryUseCase,
    private val observeLibraryCatalogUseCase: ObserveLibraryCatalogUseCase,
    private val toggleFavoriteBookUseCase: ToggleFavoriteBookUseCase,
    private val continueReadingBookUseCase: ContinueReadingBookUseCase,
    private val observeSavedWordsUseCase: ObserveSavedWordsUseCase,
    private val removeSavedWordUseCase: RemoveSavedWordUseCase,
) : ViewModel() {

    private val filterState = MutableStateFlow(LibraryFilter())
    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            ensureDemoLibraryUseCase()
        }

        viewModelScope.launch {
            observeSavedWordsUseCase(profileId).collect { saved ->
                _uiState.update { it.copy(savedWords = saved) }
            }
        }

        viewModelScope.launch {
            combine(
                childProfileRepository.observeAll(),
                observeLibraryCatalogUseCase(profileId, filterState),
                filterState,
            ) { profiles, snapshot, filter ->
                val activeProfile = profiles.firstOrNull { it.id == profileId }
                Triple(activeProfile, snapshot, filter)
            }.collect { (profile, snapshot, filter) ->
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        profileAvailable = profile != null,
                        profileName = profile?.nickname.orEmpty(),
                        profileAge = profile?.age ?: 8,
                        filter = filter,
                        books = snapshot.books,
                        favoriteBooks = snapshot.favoriteBooks,
                        recentBooks = snapshot.recentBooks,
                        totalPublishedCount = snapshot.totalPublishedCount,
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        filterState.update { it.copy(query = query) }
    }

    fun onSectionSelected(section: LibrarySection) {
        filterState.update { it.copy(section = section) }
    }

    fun onAgeGroupSelected(ageGroup: BookAgeGroup?) {
        filterState.update { current ->
            current.copy(ageGroup = if (current.ageGroup == ageGroup) null else ageGroup)
        }
    }

    fun onGenreSelected(genre: BookGenre?) {
        filterState.update { current ->
            current.copy(genre = if (current.genre == genre) null else genre)
        }
    }

    fun onDifficultySelected(difficulty: BookDifficulty?) {
        filterState.update { current ->
            current.copy(difficulty = if (current.difficulty == difficulty) null else difficulty)
        }
    }

    fun clearFilters() {
        filterState.value = LibraryFilter()
    }

    fun toggleFavorite(bookId: Long) {
        viewModelScope.launch {
            toggleFavoriteBookUseCase(profileId, bookId)
                .onSuccess { added ->
                    val message = if (added) {
                        "Libro agregado a tus favoritos."
                    } else {
                        "Libro quitado de tus favoritos."
                    }
                    _uiState.update { it.copy(statusMessage = message) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(statusMessage = error.message ?: "No se pudo actualizar favoritos.")
                    }
                }
        }
    }

    fun onContinueReading(bookId: Long) {
        viewModelScope.launch {
            continueReadingBookUseCase(profileId, bookId)
                .onSuccess { result ->
                    _uiState.update { it.copy(resumePreview = result) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(statusMessage = error.message ?: "No se pudo abrir la lectura.")
                    }
                }
        }
    }

    fun dismissResumePreview() {
        _uiState.update { it.copy(resumePreview = null) }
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

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
