package com.rmztech.commerce

/** No user identifiers, query text, token or order data. */
fun interface Analytics {
    fun screen(routePattern: String)
}
