package com.example.expirydatetracker.domain.model

import com.example.expirydatetracker.data.local.ProductEntity
import java.time.LocalDate

data class Product(
    val id: Long,
    val barcode: String?,
    val name: String,
    val imageUrl: String?,
    val expiryDate: LocalDate?,
    val status: ProductStatus
)