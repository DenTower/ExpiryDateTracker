package com.example.expirydatetracker.data.remote

import com.example.expirydatetracker.data.remote.dto.ProductDto
import com.example.expirydatetracker.util.NetworkError
import com.example.expirydatetracker.util.Result

interface ProductApi {
    suspend fun getProductByBarcode(barcode: String): Result<ProductDto, NetworkError>

    companion object {
        const val BASE_URL = "https://world.openfoodfacts.org/api/v0/product"
    }

    sealed class Endpoints(val url: String) {
        object GetProductByBarcode: Endpoints("$BASE_URL/{barcode}")
    }
}