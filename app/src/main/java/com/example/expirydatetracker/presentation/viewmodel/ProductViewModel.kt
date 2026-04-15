package com.example.expirydatetracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expirydatetracker.domain.model.Product
import com.example.expirydatetracker.domain.model.ProductResult
import com.example.expirydatetracker.domain.usecase.DeleteProductUseCase
import com.example.expirydatetracker.domain.usecase.GetConsumedProductsUseCase
import com.example.expirydatetracker.domain.usecase.GetProductsUseCase
import com.example.expirydatetracker.domain.usecase.MarkConsumedUseCase
import com.example.expirydatetracker.domain.usecase.ScanProductUseCase
import com.example.expirydatetracker.domain.usecase.UpdateProductUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductViewModel @Inject constructor(
    private val scanProductUseCase: ScanProductUseCase,
    private val getProductsUseCase: GetProductsUseCase,
    private val deleteProductUseCase: DeleteProductUseCase,
    private val markConsumedUseCase: MarkConsumedUseCase,
    private val updateProductUseCase: UpdateProductUseCase,
    private val getConsumedProductsUseCase: GetConsumedProductsUseCase
) : ViewModel() {

    val products: StateFlow<List<Product>> = getProductsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val consumedProducts: StateFlow<List<Product>> = getConsumedProductsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _productResult = MutableStateFlow<ProductResult?>(null)
    val productResult: StateFlow<ProductResult?> = _productResult

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun getProductByBarcode(barcode: String) = viewModelScope.launch {
        _isLoading.value = true
        _productResult.value = scanProductUseCase(barcode)
        _isLoading.value = false
    }

    fun addProduct(product: Product) = viewModelScope.launch {
        updateProductUseCase(product)
    }

    fun updateProduct(product: Product) = viewModelScope.launch {
        updateProductUseCase(product)
    }

    fun deleteProduct(id: Long) = viewModelScope.launch {
        deleteProductUseCase(id)
    }

    fun markConsumed(product: Product) = viewModelScope.launch {
        markConsumedUseCase(product)
    }

    fun clearResult() {
        _productResult.value = null
    }

    private val _scannedProduct = MutableStateFlow<Product?>(null)
    val scannedProduct: StateFlow<Product?> = _scannedProduct

    fun acceptScannedProduct() {
        val result = _productResult.value
        if (result is ProductResult.Found) {
            _scannedProduct.value = result.product
            _productResult.value = null
        }
    }

    fun clearScannedProduct() {
        _scannedProduct.value = null
    }

    private val _scannedDate = MutableStateFlow<String?>(null)
    val scannedDate: StateFlow<String?> = _scannedDate

    fun setScannedDate(date: String) {
        _scannedDate.value = date
    }

    fun clearScannedDate() {
        _scannedDate.value = null
    }
}
