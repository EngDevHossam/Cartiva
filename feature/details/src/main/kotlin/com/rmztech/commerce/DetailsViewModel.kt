package com.rmztech.commerce

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

class DetailsViewModel(private val saved: SavedStateHandle) : ViewModel() {
    val state = saved.getStateFlow("ui", DetailsUiState())

    fun onAction(action: DetailsUiAction) {
        val current = state.value
        saved["ui"] = when (action) {
            is DetailsUiAction.Color -> current.copy(selected = action.id)
            DetailsUiAction.Reviews -> current.copy(reviews = !current.reviews)
        }
    }
}
