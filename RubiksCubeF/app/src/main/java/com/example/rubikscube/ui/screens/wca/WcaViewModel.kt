package com.example.rubikscube.ui.screens.wca

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.rubikscube.auth.SessionExpiredException
import com.example.rubikscube.auth.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val DATE_FMT: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

enum class CompetitionFilter(val label: String) {
    ALL("Все"),
    RUSSIA("Россия")
}

data class Competition(
    val id: String,
    val name: String,
    val city: String,
    val country: String,
    val from: LocalDate,
    val till: LocalDate,
)

data class WcaUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val competitions: List<Competition> = emptyList(),
    val filter: CompetitionFilter = CompetitionFilter.ALL
) {
    val visibleCompetitions: List<Competition>
        get() = when (filter) {
            CompetitionFilter.ALL -> competitions
            CompetitionFilter.RUSSIA -> competitions.filter { it.country == "RU" }
        }
}

class WcaViewModel(application: Application) : AndroidViewModel(application) {

    private val session = SessionManager.get(application)

    private val _state = MutableStateFlow(WcaUiState())
    val state: StateFlow<WcaUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun onFilterChange(f: CompetitionFilter) {
        _state.update { it.copy(filter = f) }
    }

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val hadData = _state.value.competitions.isNotEmpty()

            _state.update {
                it.copy(
                    isLoading = !hadData,
                    isRefreshing = hadData,
                    error = null
                )
            }

            try {
                val list = fetchCompetitions()
                _state.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = null,
                        competitions = list
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = when (e) {
                    is SessionExpiredException ->
                        "Войдите в аккаунт, чтобы загрузить соревнования."
                    else ->
                        e.message ?: "Не удалось загрузить соревнования"
                }
                _state.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = message
                    )
                }
            }
        }
    }

    private suspend fun fetchCompetitions(): List<Competition> =
        session.authenticated(
            path = "/api/competitions/upcoming",
            method = "GET"
        ) { responseText, _ ->
            // Parse runs on IO because SessionManager.authenticated
            // calls this lambda inside withContext(Dispatchers.IO).
            parseCompetitions(responseText)
        }

    private fun parseCompetitions(body: String): List<Competition> {
        val arr = JSONArray(body)
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    Competition(
                        id = o.getString("id"),
                        name = o.getString("name"),
                        city = o.getString("city"),
                        country = o.getString("country"),
                        from = LocalDate.parse(o.getString("from"), DATE_FMT),
                        till = LocalDate.parse(o.getString("till"), DATE_FMT),
                    )
                )
            }
        }
    }
}