package com.rmztech.commerce

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

class DeliveryViewModel(private val saved: SavedStateHandle) : ViewModel() {
    val state = saved.getStateFlow("ui", DeliveryUiState())

    fun onAction(action: DeliveryUiAction) {
        val current = state.value
        saved["ui"] = when (action) {
            is DeliveryUiAction.Edit -> current.copy(draft = action.text.take(150))
            is DeliveryUiAction.Open -> current.copy(open = true, draft = action.initial)
            DeliveryUiAction.Close -> current.copy(open = false)
        }
    }
}
