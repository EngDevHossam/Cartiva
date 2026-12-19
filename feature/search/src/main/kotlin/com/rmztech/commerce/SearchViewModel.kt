package com.rmztech.commerce

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SearchViewModel(private val saved: SavedStateHandle) : ViewModel() {
    val state = saved.getStateFlow("ui", SearchUiState())

    init {
        viewModelScope.launch {
            state.map { it.query }.distinctUntilChanged().collectLatest { text ->
                if (text.isNotBlank()) delay(300)
                saved["ui"] = state.value.copy(applied = text.trim())
            }
        }
    }

    fun onAction(action: SearchUiAction) {
        val current = state.value
        saved["ui"] = when (action) {
            is SearchUiAction.Text -> current.copy(query = action.value)
            is SearchUiAction.Category -> current.copy(category = action.name)
            is SearchUiAction.Sort -> current.copy(sort = action.order)
            SearchUiAction.Stock -> current.copy(stock = !current.stock)
            SearchUiAction.Filters -> current.copy(filters = !current.filters)
        }
    }
}
