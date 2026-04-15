package com.example.expirydatetracker.domain.usecase

import com.example.expirydatetracker.domain.ProductRepository
import com.example.expirydatetracker.domain.model.Product
import com.example.expirydatetracker.domain.model.ProductStatus

class MarkConsumedUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(product: Product) {
        repository.upsertProduct(product.copy(status = ProductStatus.CONSUMED))
    }
}
