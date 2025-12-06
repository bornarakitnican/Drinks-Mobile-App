package com.example.piceapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.piceapp.data.DrinksRepository
import com.example.piceapp.model.CategoryType
import com.example.piceapp.model.Drink
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DrinksUiState(
    val loading: Boolean = true,
    val data: List<Drink> = emptyList(),
    val error: String? = null,
    val category: CategoryType
)

class DrinksViewModel(
    private val category: CategoryType,
    private val repo: DrinksRepository = DrinksRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(
        DrinksUiState(loading = true, data = emptyList(), error = null, category = category)
    )
    val state: StateFlow<DrinksUiState> = _state

    init {
        viewModelScope.launch {
            repo.drinksBy(category).collect { res ->
                _state.update { prev ->
                    res.fold(
                        onSuccess = { list -> prev.copy(loading = false, data = list, error = null) },
                        onFailure = { e -> prev.copy(loading = false, data = emptyList(), error = e.message) }
                    )
                }
            }
        }
    }
}
