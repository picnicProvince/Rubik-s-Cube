package com.example.rubikscube.data

import com.example.rubikscube.ui.screens.history.SolveItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Временное хранилище сборок в памяти.
 * Живёт, пока живо приложение. При перезапуске данные пропадут.
 * Позже заменим на Room или на сервер — интерфейс останется тот же.
 */
object SolveRepository {

    private val _solves = MutableStateFlow<List<SolveItem>>(emptyList())
    val solves: StateFlow<List<SolveItem>> = _solves.asStateFlow()

    fun add(solve: SolveItem) {
        _solves.update { listOf(solve) + it }
    }

    fun clear() {
        _solves.value = emptyList()
    }
}