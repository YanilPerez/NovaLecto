package com.novalecto.presentation.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novalecto.domain.model.BookDetailInfo
import com.novalecto.domain.model.ResumeReadingResult
import com.novalecto.domain.usecase.ContinueReadingBookUseCase
import com.novalecto.domain.usecase.EnsureDemoLibraryUseCase
import com.novalecto.domain.usecase.ObserveBookDetailUseCase
import com.novalecto.domain.usecase.ToggleFavoriteBookUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookDetailUiState(
    val isLoading: Boolean = true,
    val detail: BookDetailInfo? = null,
    val resumePreview: ResumeReadingResult? = null,
    val statusMessage: String? = null,
)

class BookDetailViewModel(
    private val profileId: Long,
    private val bookId: Long,
    private val ensureDemoLibraryUseCase: EnsureDemoLibraryUseCase,
    private val observeBookDetailUseCase: ObserveBookDetailUseCase,
    private val toggleFavoriteBookUseCase: ToggleFavoriteBookUseCase,
    private val continueReadingBookUseCase: ContinueReadingBookUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookDetailUiState())
    val uiState: StateFlow<BookDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            ensureDemoLibraryUseCase()
        }

        viewModelScope.launch {
            observeBookDetailUseCase(profileId, bookId).collect { detail ->
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        detail = detail,
                    )
                }
            }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            toggleFavoriteBookUseCase(profileId, bookId)
                .onSuccess { added ->
                    val message = if (added) {
                        "Agregado a tus favoritos."
                    } else {
                        "Quitado de tus favoritos."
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

    fun onContinueReading() {
        viewModelScope.launch {
            continueReadingBookUseCase(profileId, bookId)
                .onSuccess { result ->
                    _uiState.update { it.copy(resumePreview = result) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(statusMessage = error.message ?: "No se pudo preparar la lectura.")
                    }
                }
        }
    }

    fun dismissResumePreview() {
        _uiState.update { it.copy(resumePreview = null) }
    }

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
