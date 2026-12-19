package com.rmztech.commerce

sealed interface ConfirmationUiAction {
    data object MaskAddress : ConfirmationUiAction
}
