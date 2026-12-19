package com.rmztech.commerce

sealed interface WishlistUiAction {
    data object ToggleSort : WishlistUiAction
}
