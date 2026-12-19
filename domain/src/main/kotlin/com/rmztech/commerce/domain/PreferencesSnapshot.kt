package com.rmztech.commerce.domain


data class PreferencesSnapshot(val basket: Basket, val saved: Set<String>, val receipt: Receipt?, val orders: List<Receipt> = listOfNotNull(receipt))
