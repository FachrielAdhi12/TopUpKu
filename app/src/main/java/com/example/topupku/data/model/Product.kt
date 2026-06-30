package com.example.topupku.data.model

data class Product(
    val id: String = "",
    val name: String = "",
    val soldCount: Long = 0L, // Sekarang menggunakan angka (Long)
    val category: String = "",
    val iconUrl: String = "",
    val isBestSeller: Boolean = false
)
