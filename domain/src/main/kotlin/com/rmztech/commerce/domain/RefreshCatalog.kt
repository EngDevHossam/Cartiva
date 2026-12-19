package com.rmztech.commerce.domain


class RefreshCatalog(private val catalog: CatalogRepository) {
    suspend operator fun invoke() {
        catalog.seed()
        catalog.refresh()
    }
}
