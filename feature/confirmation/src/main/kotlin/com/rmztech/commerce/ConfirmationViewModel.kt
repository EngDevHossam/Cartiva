package com.rmztech.commerce

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

class ConfirmationViewModel(private val saved: SavedStateHandle) : ViewModel() {
    val state = saved.getStateFlow("ui", ConfirmationUiState())

    fun onAction(action: ConfirmationUiAction) {
        val current = state.value
        saved["ui"] = when (action) {
            ConfirmationUiAction.MaskAddress -> current.copy(hidden = !current.hidden)
        }
    }
}
