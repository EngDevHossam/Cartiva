package com.rmztech.commerce.domain

import kotlinx.coroutines.flow.combine

class ObserveShop(catalog: CatalogRepository, orders: OrderRepository) {
    val snapshots = combine(catalog.products, orders.preferences, ::Snapshot)
}
