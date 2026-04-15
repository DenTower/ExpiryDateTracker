package com.example.expirydatetracker.domain.usecase

import com.example.expirydatetracker.domain.ProductRepository
import com.example.expirydatetracker.domain.model.Product
import com.example.expirydatetracker.domain.model.ProductStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetConsumedProductsUseCase(
    private val repository: ProductRepository
) {
    operator fun invoke(): Flow<List<Product>> {
        return repository.getProducts().map { list ->
            list.filter { it.status == ProductStatus.CONSUMED }
        }
    }
}
