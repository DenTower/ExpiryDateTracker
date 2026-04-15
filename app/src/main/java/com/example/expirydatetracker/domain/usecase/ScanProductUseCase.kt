package com.example.expirydatetracker.domain.usecase

import com.example.expirydatetracker.domain.ProductRepository
import com.example.expirydatetracker.domain.model.ProductResult

class ScanProductUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(barcode: String): ProductResult {
        return repository.getProductByBarcode(barcode)
    }
}