package com.rmztech.commerce

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

class HomeViewModel(private val saved: SavedStateHandle) : ViewModel() {
    val state = saved.getStateFlow("ui", HomeUiState())

    fun onAction(action: HomeUiAction) {
        val current = state.value
        saved["ui"] = when (action) {
            is HomeUiAction.SelectCategory -> current.copy(category = action.name)
        }
    }
}
