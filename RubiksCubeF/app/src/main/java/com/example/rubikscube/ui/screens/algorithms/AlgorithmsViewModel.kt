package com.example.rubikscube.ui.screens.algorithms

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class FormulaCategory(val label: String) {
    ALL("Все"),
    OLL("OLL"),
    PLL("PLL"),
    F2L("F2L"),
    CROSS("Крест"),
    BASICS("Базовые")
}

data class Formula(
    val id: String,
    val name: String,
    val category: FormulaCategory,
    val algorithm: String,
    val isFavorite: Boolean = false
)

data class AlgorithmsUiState(
    val query: String = "",
    val category: FormulaCategory = FormulaCategory.ALL,
    val formulas: List<Formula> = emptyList()
) {
    val visibleFormulas: List<Formula>
        get() {
            val byCategory = if (category == FormulaCategory.ALL) formulas
            else formulas.filter { it.category == category }
            if (query.isBlank()) return byCategory
            val q = query.trim().lowercase()
            return byCategory.filter {
                it.name.lowercase().contains(q) || it.algorithm.lowercase().contains(q)
            }
        }
}

class AlgorithmsViewModel : ViewModel() {

    private val _state = MutableStateFlow(AlgorithmsUiState(formulas = mockFormulas()))
    val state: StateFlow<AlgorithmsUiState> = _state.asStateFlow()

    fun onQueryChange(q: String) {
        _state.update { it.copy(query = q) }
    }

    fun onCategoryChange(c: FormulaCategory) {
        _state.update { it.copy(category = c) }
    }

    fun toggleFavorite(id: String) {
        _state.update { s ->
            s.copy(formulas = s.formulas.map {
                if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it
            })
        }
    }

    // Заглушка. Заменим на загрузку из БД/сервера позже.
    private fun mockFormulas(): List<Formula> = listOf(
        Formula("t_perm", "T-Perm", FormulaCategory.PLL,
            "R U R' U' R' F R2 U' R' U' R U R' F'", isFavorite = true),
        Formula("y_perm", "Y-Perm", FormulaCategory.PLL,
            "F R U' R' U' R U R' F' R U R' U' R' F R F'"),
        Formula("ua_perm", "Ua-Perm", FormulaCategory.PLL,
            "R U' R U R U R U' R' U' R2"),
        Formula("ub_perm", "Ub-Perm", FormulaCategory.PLL,
            "R2 U R U R' U' R' U' R' U R'"),
        Formula("h_perm", "H-Perm", FormulaCategory.PLL,
            "M2 U M2 U2 M2 U M2"),
        Formula("z_perm", "Z-Perm", FormulaCategory.PLL,
            "M' U M2 U M2 U M' U2 M2"),
        Formula("ja_perm", "Ja-Perm", FormulaCategory.PLL,
            "R' U L' U2 R U' R' U2 R L"),
        Formula("jb_perm", "Jb-Perm", FormulaCategory.PLL,
            "R U R' F' R U R' U' R' F R2 U' R'"),

        Formula("oll_21", "OLL 21 — H", FormulaCategory.OLL,
            "R U R' U R U' R' U R U2 R'", isFavorite = true),
        Formula("oll_22", "OLL 22 — Pi", FormulaCategory.OLL,
            "R U2 R2 U' R2 U' R2 U2 R"),
        Formula("oll_23", "OLL 23 — Headlights", FormulaCategory.OLL,
            "R2 D R' U2 R D' R' U2 R'"),
        Formula("oll_24", "OLL 24", FormulaCategory.OLL,
            "r U R' U' r' F R F'"),
        Formula("oll_25", "OLL 25", FormulaCategory.OLL,
            "F' r U R' U' r' F R"),
        Formula("oll_26", "OLL 26 — Antisune", FormulaCategory.OLL,
            "R U2 R' U' R U' R'"),

        Formula("f2l_basic1", "F2L basic 1", FormulaCategory.F2L,
            "U R U' R'"),
        Formula("f2l_basic2", "F2L basic 2", FormulaCategory.F2L,
            "U' F' U F"),
        Formula("f2l_basic3", "F2L basic 3", FormulaCategory.F2L,
            "F' U' F"),
        Formula("f2l_basic4", "F2L basic 4", FormulaCategory.F2L,
            "R U R'"),

        Formula("cross_1", "Крест — Daisy", FormulaCategory.CROSS,
            "F R U R' U' F'"),
        Formula("cross_2", "Крест — ребро на месте", FormulaCategory.CROSS,
            "U R U' R' U' F' U F"),

        Formula("sexy", "Sexy move", FormulaCategory.BASICS,
            "R U R' U'", isFavorite = true),
        Formula("sledge", "Sledgehammer", FormulaCategory.BASICS,
            "R' F R F'"),
        Formula("sune", "Sune", FormulaCategory.BASICS,
            "R U R' U R U2 R'"),
        Formula("antisune", "Antisune", FormulaCategory.BASICS,
            "R U2 R' U' R U' R'")
    )
}