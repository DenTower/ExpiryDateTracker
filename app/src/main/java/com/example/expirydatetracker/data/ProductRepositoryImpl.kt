package com.example.expirydatetracker.data

import com.example.expirydatetracker.data.local.ProductDao
import com.example.expirydatetracker.data.mapper.toDomain
import com.example.expirydatetracker.data.mapper.toEntity
import com.example.expirydatetracker.data.remote.ProductApi
import com.example.expirydatetracker.domain.ProductRepository
import com.example.expirydatetracker.domain.model.Product
import com.example.expirydatetracker.domain.model.ProductResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.example.expirydatetracker.util.onError
import com.example.expirydatetracker.util.onSuccess
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val productDao: ProductDao,
    private val api: ProductApi
): ProductRepository {

    override suspend fun upsertProduct(product: Product) {
        productDao.upsertProduct(product.toEntity())
    }

    override suspend fun deleteProduct(id: Long) {
        productDao.deleteProduct(id)
    }

    override fun getProducts(): Flow<List<Product>> {
        return productDao.getProducts().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getProductByBarcode(barcode: String): ProductResult {
        api.getProductByBarcode(barcode)
            .onSuccess { productDto ->
                return when (productDto.status) {
                    1 -> {
                        if(productDto.product != null) {
                            ProductResult.Found(productDto.toDomain(barcode))
                        } else {
                            ProductResult.NotFound(barcode)
                        }
                    }

                    0 -> ProductResult.NotFound(barcode)

                    else -> ProductResult.Error("Unknown status")
                }
            }
            .onError { networkError ->
                return ProductResult.Error(networkError.name)
            }
        return ProductResult.Error("Unknown error")
    }
}