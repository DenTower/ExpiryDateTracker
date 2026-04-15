package com.example.expirydatetracker.domain.model

sealed interface ProductResult {

    data class Found(
        val product: Product
    ) : ProductResult

    data class NotFound(val barcode: String) : ProductResult

    data class Error(
        val message: String
    ) : ProductResult
}