package com.example.expirydatetracker.data.mapper

import com.example.expirydatetracker.data.local.ProductEntity
import com.example.expirydatetracker.data.remote.dto.ProductDto
import com.example.expirydatetracker.domain.model.Product
import com.example.expirydatetracker.domain.model.ProductStatus
import java.time.LocalDate

fun ProductEntity.toDomain(): Product {
    val computedStatus = when {
        status == ProductStatus.CONSUMED -> ProductStatus.CONSUMED
        expiryDate != null && !expiryDate.isAfter(LocalDate.now()) -> ProductStatus.EXPIRED
        else -> ProductStatus.FRESH
    }
    return Product(
        id = id,
        barcode = barcode,
        name = name,
        imageUrl = imageUrl,
        expiryDate = expiryDate,
        status = computedStatus
    )
}

fun Product.toEntity(): ProductEntity {
    return ProductEntity(
        id = id,
        barcode = barcode,
        name = name,
        imageUrl = imageUrl,
        expiryDate = expiryDate,
        status = status
    )
}

fun ProductDto.toDomain(barcode: String): Product {
    return Product(
        id = 0,
        barcode = barcode,
        name = product?.name ?: "",
        imageUrl = product?.imageUrl,
        expiryDate = null,
        status = ProductStatus.FRESH
    )
}