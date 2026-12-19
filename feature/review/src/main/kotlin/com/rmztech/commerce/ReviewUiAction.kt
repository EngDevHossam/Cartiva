package com.rmztech.commerce

sealed interface ReviewUiAction {
    data class Payment(val card: Boolean) : ReviewUiAction
    data object ToggleItems : ReviewUiAction
}
