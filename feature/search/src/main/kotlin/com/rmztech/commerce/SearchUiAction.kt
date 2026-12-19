package com.rmztech.commerce

sealed interface SearchUiAction {
    data class Text(val value: String) : SearchUiAction
    data class Category(val name: String?) : SearchUiAction
    data class Sort(val order: Int) : SearchUiAction
    data object Stock : SearchUiAction
    data object Filters : SearchUiAction
}
