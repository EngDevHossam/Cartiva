package com.rmztech.commerce

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

class CartViewModel(private val saved: SavedStateHandle) : ViewModel() {
    val state = saved.getStateFlow("ui", CartUiState())

    fun onAction(action: CartUiAction) {
        val current = state.value
        saved["ui"] = when (action) {
            is CartUiAction.Edit -> current.copy(code = action.text, invalid = false)
            is CartUiAction.Apply -> current.copy(invalid = !action.text.trim().equals("SAVE10", true))
        }
    }
}
