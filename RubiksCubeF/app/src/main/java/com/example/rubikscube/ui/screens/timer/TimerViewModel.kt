package com.example.rubikscube.ui.screens.timer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rubikscube.data.SolveRepository
import com.example.rubikscube.ui.screens.history.SolveItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random
import java.util.UUID

enum class TimerPhase { IDLE, INSPECTION, RUNNING, STOPPED }

data class TimerUiState(
    val phase: TimerPhase = TimerPhase.IDLE,
    val elapsedMs: Long = 0L,
    val inspectionLeft: Int = 15,
    val scramble: String = "",
    val lastSolves: List<Long> = emptyList(),
    val isConnected: Boolean = false
)

class TimerViewModel : ViewModel() {

    private val _state = MutableStateFlow(TimerUiState(scramble = generateScramble()))
    val state: StateFlow<TimerUiState> = _state.asStateFlow()

    private var tickJob: Job? = null
    private var inspectionJob: Job? = null
    private var startAt = 0L

    fun onMainButton() {
        when (_state.value.phase) {
            TimerPhase.IDLE -> startInspection()
            TimerPhase.INSPECTION -> startRun()
            TimerPhase.RUNNING -> stop()
            TimerPhase.STOPPED -> reset()
        }
    }

    private fun startInspection() {
        _state.update { it.copy(phase = TimerPhase.INSPECTION, inspectionLeft = 15) }
        inspectionJob?.cancel()
        inspectionJob = viewModelScope.launch {
            var left = 15
            while (left > 0) {
                delay(1_000)
                left--
                _state.update { it.copy(inspectionLeft = left) }
            }
            startRun()
        }
    }

    private fun startRun() {
        inspectionJob?.cancel()
        tickJob?.cancel()
        startAt = System.currentTimeMillis()
        _state.update { it.copy(phase = TimerPhase.RUNNING, elapsedMs = 0L) }
        tickJob = viewModelScope.launch {
            while (true) {
                _state.update { it.copy(elapsedMs = System.currentTimeMillis() - startAt) }
                delay(16)
            }
        }
    }

    private fun stop() {
        tickJob?.cancel()
        val finalMs = _state.value.elapsedMs
        val currentScramble = _state.value.scramble

        // Сохраняем сборку в общий репозиторий — её увидит HistoryViewModel
        SolveRepository.add(
            SolveItem(
                id = UUID.randomUUID().toString(),
                durationMs = finalMs,
                scramble = currentScramble,
                timestampMs = System.currentTimeMillis(),
                isAnalyzed = false
            )
        )

        _state.update {
            it.copy(
                phase = TimerPhase.STOPPED,
                lastSolves = (listOf(finalMs) + it.lastSolves).take(5)
            )
        }
    }

    fun reset() {
        tickJob?.cancel()
        inspectionJob?.cancel()
        _state.update {
            it.copy(phase = TimerPhase.IDLE, elapsedMs = 0L, inspectionLeft = 15)
        }
    }

    fun newScramble() {
        _state.update { it.copy(scramble = generateScramble()) }
    }

    private fun generateScramble(): String {
        val faces = listOf("R", "L", "U", "D", "F", "B")
        val suffixes = listOf("", "'", "2")
        val axisOf = mapOf("R" to "x", "L" to "x", "U" to "y", "D" to "y", "F" to "z", "B" to "z")
        val result = mutableListOf<String>()
        var prevFace = ""
        var prevAxis = ""
        while (result.size < 20) {
            val face = faces.random()
            val axis = axisOf.getValue(face)
            if (face == prevFace) continue
            if (axis == prevAxis && Random.nextInt(10) < 7) continue
            result += face + suffixes.random()
            prevFace = face
            prevAxis = axis
        }
        return result.joinToString(" ")
    }
}