package com.example.expirydatetracker.domain

import com.example.expirydatetracker.data.local.ProductDao
import com.example.expirydatetracker.domain.model.Product
import com.example.expirydatetracker.domain.model.ProductResult
import kotlinx.coroutines.flow.Flow

interface ProductRepository {

    suspend fun upsertProduct(product: Product)

    suspend fun deleteProduct(id: Long)

    fun getProducts(): Flow<List<Product>>

    suspend fun getProductByBarcode(barcode: String): ProductResult
}