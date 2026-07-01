package com.example.topupku.data.model

data class Product(
    val id: String = "",
    val name: String = "",
    val soldCount: Long = 0L,
    val category: String = "",
    val iconUrl: String = "",
    val isBestSeller: Boolean = false,
    val isFavorite: Boolean = false,
    val nominals: List<Nominal> = emptyList() // Field baru untuk daftar nominal
)

data class Nominal(
    val id: String = "",
    val name: String = "",
    val price: Long = 0L // Harga dalam angka agar mudah diolah
)
