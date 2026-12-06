package com.novalecto.presentation.child

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novalecto.domain.model.ChildIsolatedSummary
import com.novalecto.domain.model.LibraryBookItem
import com.novalecto.domain.model.LibraryFilter
import com.novalecto.domain.usecase.EnsureDemoLibraryUseCase
import com.novalecto.domain.usecase.ObserveChildIsolatedSummaryUseCase
import com.novalecto.domain.usecase.ObserveLibraryCatalogUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChildHomeUiState(
    val isLoading: Boolean = true,
    val summary: ChildIsolatedSummary? = null,
    val recentBook: LibraryBookItem? = null,
    val publishedBooksCount: Int = 0,
)

class ChildHomeViewModel(
    private val profileId: Long,
    private val observeChildIsolatedSummaryUseCase: ObserveChildIsolatedSummaryUseCase,
    private val observeLibraryCatalogUseCase: ObserveLibraryCatalogUseCase,
    private val ensureDemoLibraryUseCase: EnsureDemoLibraryUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChildHomeUiState())
    val uiState: StateFlow<ChildHomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            ensureDemoLibraryUseCase()
        }

        viewModelScope.launch {
            combine(
                observeChildIsolatedSummaryUseCase(profileId),
                observeLibraryCatalogUseCase(profileId, flowOf(LibraryFilter())),
            ) { summary, catalog ->
                val lastOpenedBook = summary?.profile?.lastOpenedBookId?.let { lastId ->
                    catalog.recentBooks.firstOrNull { it.book.id == lastId }
                        ?: catalog.books.firstOrNull { it.book.id == lastId }
                } ?: catalog.recentBooks.firstOrNull()

                ChildHomeUiState(
                    isLoading = false,
                    summary = summary,
                    recentBook = lastOpenedBook,
                    publishedBooksCount = catalog.totalPublishedCount,
                )
            }.collect { nextState ->
                _uiState.update { nextState }
            }
        }
    }
}
