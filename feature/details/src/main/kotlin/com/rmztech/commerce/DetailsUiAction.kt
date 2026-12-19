package com.rmztech.commerce

sealed interface DetailsUiAction {
    data class Color(val id: Int) : DetailsUiAction
    data object Reviews : DetailsUiAction
}
