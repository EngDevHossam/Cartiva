package com.rmztech.commerce

sealed interface DeliveryUiAction {
    data class Edit(val text: String) : DeliveryUiAction
    data class Open(val initial: String) : DeliveryUiAction
    data object Close : DeliveryUiAction
}
