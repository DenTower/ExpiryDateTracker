package com.example.expirydatetracker.presentation.nav

object Routes {
    const val MAIN = "main"
    const val HISTORY = "history"
    const val SCAN = "scan/{target}"
    const val PRODUCT = "product/{mode}?productId={productId}&barcode={barcode}"

    fun scan(target: String = "barcode"): String = "scan/$target"

    fun product(mode: String, productId: Long? = null, barcode: String? = null): String {
        val base = "product/$mode"
        val params = mutableListOf<String>()
        productId?.let { params.add("productId=$it") }
        barcode?.let { params.add("barcode=$it") }
        return if (params.isEmpty()) base else "$base?${params.joinToString("&")}"
    }
}
