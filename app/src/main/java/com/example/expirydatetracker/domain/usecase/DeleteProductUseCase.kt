package com.example.expirydatetracker.domain.usecase

import com.example.expirydatetracker.domain.ProductRepository

class DeleteProductUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(id: Long) {
        repository.deleteProduct(id)
    }
}
