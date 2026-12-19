package com.rmztech.commerce.domain


data class Search(val text: String, val category: String?, val sort: Int, val available: Boolean)
