package com.rmztech.commerce

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

class WishlistViewModel(private val saved: SavedStateHandle) : ViewModel() {
    val state = saved.getStateFlow("ui", WishlistUiState())

    fun onAction(action: WishlistUiAction) {
        val current = state.value
        saved["ui"] = when (action) {
            WishlistUiAction.ToggleSort -> current.copy(byPrice = !current.byPrice)
        }
    }
}
