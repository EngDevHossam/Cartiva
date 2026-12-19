package com.rmztech.commerce

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

class ReviewViewModel(private val saved: SavedStateHandle) : ViewModel() {
    val state = saved.getStateFlow("ui", ReviewUiState())

    fun onAction(action: ReviewUiAction) {
        val current = state.value
        saved["ui"] = when (action) {
            is ReviewUiAction.Payment -> current.copy(card = action.card)
            ReviewUiAction.ToggleItems -> current.copy(expanded = !current.expanded)
        }
    }
}
