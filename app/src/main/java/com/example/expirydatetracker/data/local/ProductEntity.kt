package com.example.expirydatetracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.expirydatetracker.domain.model.ProductStatus
import java.time.LocalDate

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val barcode: String?,
    val name: String,
    val imageUrl: String?,
    val expiryDate: LocalDate?,
    val status: ProductStatus
)
