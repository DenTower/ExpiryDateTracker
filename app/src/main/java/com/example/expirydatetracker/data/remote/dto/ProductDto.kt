package com.example.expirydatetracker.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    val code: String? = null,

    val product: ProductInfoDto? = null,

    val status: Int? = null
)

@Serializable
data class ProductInfoDto(

    @SerialName("product_name")
    val name: String? = null,

    val brands: String? = null,

    @SerialName("image_url")
    val imageUrl: String? = null,

    val nutriments: NutrimentsDto? = null
)

@Serializable
data class NutrimentsDto(

    @SerialName("energy-kcal_100g")
    val calories: Double? = null,

    @SerialName("proteins_100g")
    val proteins: Double? = null,

    @SerialName("fat_100g")
    val fat: Double? = null,

    @SerialName("carbohydrates_100g")
    val carbs: Double? = null
)
