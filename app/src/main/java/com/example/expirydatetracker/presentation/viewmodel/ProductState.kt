package com.example.expirydatetracker.presentation.viewmodel

import com.example.expirydatetracker.domain.model.Product

data class ProductState(
    val productList: List<Product> = emptyList()
)
