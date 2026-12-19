package com.rmztech.commerce

data class SearchUiState(
    val query: String = "",
    val applied: String = "",
    val category: String? = null,
    val sort: Int = 0,
    val stock: Boolean = false,
    val filters: Boolean = false
) : java.io.Serializable
