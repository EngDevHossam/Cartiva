package com.rmztech.commerce

sealed interface CartUiAction {
    data class Edit(val text: String) : CartUiAction
    data class Apply(val text: String) : CartUiAction
}
