package com.example.topupku.data.model

import com.google.firebase.Timestamp

data class Transaction(
    val id: String = "",
    val userId: String = "", // ID Pengguna yang melakukan transaksi
    val productName: String = "",
    val targetId: String = "",
    val nominalName: String = "",
    val price: String = "",
    val paymentMethod: String = "",
    val status: String = "Menunggu Pembayaran",
    val timestamp: Timestamp = Timestamp.now()
)
