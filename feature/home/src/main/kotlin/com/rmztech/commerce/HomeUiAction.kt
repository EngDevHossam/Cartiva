package com.rmztech.commerce

sealed interface HomeUiAction {
    data class SelectCategory(val name: String?) : HomeUiAction
}
