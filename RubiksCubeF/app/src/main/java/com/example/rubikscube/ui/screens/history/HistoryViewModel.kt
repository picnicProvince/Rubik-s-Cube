package com.example.rubikscube.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rubikscube.data.SolveRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HistoryFilter(val label: String) {
    ALL("Все"),
    TODAY("Сегодня"),
    WEEK("Неделя"),
    BEST("Лучшие")
}

data class SolveItem(
    val id: String,
    val durationMs: Long,
    val scramble: String,
    val timestampMs: Long,
    val isAnalyzed: Boolean
)

data class HistoryUiState(
    val filter: HistoryFilter = HistoryFilter.ALL,
    val allSolves: List<SolveItem> = emptyList()
) {
    val visibleSolves: List<SolveItem>
        get() {
            val now = System.currentTimeMillis()
            val dayMs = 24 * 60 * 60 * 1000L
            return when (filter) {
                HistoryFilter.ALL -> allSolves
                HistoryFilter.TODAY -> allSolves.filter { now - it.timestampMs < dayMs }
                HistoryFilter.WEEK -> allSolves.filter { now - it.timestampMs < 7 * dayMs }
                HistoryFilter.BEST -> allSolves.sortedBy { it.durationMs }.take(10)
            }
        }
}

class HistoryViewModel : ViewModel() {

    private val _state = MutableStateFlow(HistoryUiState())
    val state: StateFlow<HistoryUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            SolveRepository.solves.collect { list ->
                _state.update { it.copy(allSolves = list) }
            }
        }
    }

    fun onFilterChange(filter: HistoryFilter) {
        _state.update { it.copy(filter = filter) }
    }
}