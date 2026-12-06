package com.novalecto.presentation.child

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novalecto.domain.model.ChildIsolatedSummary
import com.novalecto.domain.usecase.ObserveChildIsolatedSummaryUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChildHomeUiState(
    val isLoading: Boolean = true,
    val summary: ChildIsolatedSummary? = null,
)

class ChildHomeViewModel(
    private val profileId: Long,
    private val observeChildIsolatedSummaryUseCase: ObserveChildIsolatedSummaryUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChildHomeUiState())
    val uiState: StateFlow<ChildHomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeChildIsolatedSummaryUseCase(profileId).collect { summary ->
                _uiState.update {
                    ChildHomeUiState(
                        isLoading = false,
                        summary = summary,
                    )
                }
            }
        }
    }
}
