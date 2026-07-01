package com.example.topupku.data.repository

import com.example.topupku.data.model.Product
import com.example.topupku.data.model.Transaction
import com.example.topupku.utils.Resource
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class TopUpRepository {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun saveTransaction(transaction: Transaction): Resource<Unit> {
        return try {
            firestore.collection("transactions").add(transaction).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Gagal menyimpan transaksi")
        }
    }

    fun getUserTransactions(userId: String): Flow<Resource<List<Transaction>>> = callbackFlow {
        trySend(Resource.Loading)
        val subscription = firestore.collection("transactions")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Unknown Error"))
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val transactions = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Transaction::class.java)?.copy(id = doc.id)
                    }
                    trySend(Resource.Success(transactions))
                }
            }
        awaitClose { subscription.remove() }
    }

    fun getBestSellerProducts(): Flow<Resource<List<Product>>> = callbackFlow {
        trySend(Resource.Loading)
        
        val subscription = firestore.collection("products")
            .whereEqualTo("isBestSeller", true)
            .orderBy("soldCount", Query.Direction.DESCENDING) // Urutan otomatis berdasarkan soldCount (Angka)
            .limit(5)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Unknown Error"))
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    try {
                        val products = snapshot.documents.mapNotNull { doc ->
                            try {
                                doc.toObject(Product::class.java)?.copy(id = doc.id)
                            } catch (e: Exception) {
                                // Jika satu dokumen error, log-kan saja, jangan crash
                                null 
                            }
                        }
                        trySend(Resource.Success(products))
                    } catch (e: Exception) {
                        trySend(Resource.Error("Format data salah: ${e.message}"))
                    }
                }
            }

        awaitClose { subscription.remove() }
    }

    fun getAllProducts(): Flow<Resource<List<Product>>> = callbackFlow {
        trySend(Resource.Loading)

        val subscription = firestore.collection("products")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Unknown Error"))
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    try {
                        val products = snapshot.documents.mapNotNull { doc ->
                            try {
                                doc.toObject(Product::class.java)?.copy(id = doc.id)
                            } catch (e: Exception) {
                                // Jika satu dokumen error, log-kan saja, jangan crash
                                null 
                            }
                        }
                        trySend(Resource.Success(products))
                    } catch (e: Exception) {
                        trySend(Resource.Error("Format data salah: ${e.message}"))
                    }
                }
            }

        awaitClose { subscription.remove() }
    }

    fun getProductsByCategory(category: String): Flow<Resource<List<Product>>> = callbackFlow {
        trySend(Resource.Loading)

        // Kita gunakan query untuk mencari kategori yang mengandung kata kunci tertentu
        // Namun Firestore tidak mendukung 'contains' secara native untuk string dalam query sederhana
        // Jadi kita ambil semua produk dan memfilternya di repository atau viewmodel
        // Untuk efisiensi, kita ambil semua produk lalu filter berdasarkan kata kunci yang diminta
        
        val subscription = firestore.collection("products")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Unknown Error"))
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    try {
                        val allProducts = snapshot.documents.mapNotNull { doc ->
                            doc.toObject(Product::class.java)?.copy(id = doc.id)
                        }
                        
                        // Filter berdasarkan kategori
                        val filteredProducts = allProducts.filter { product ->
                            val cat = product.category.lowercase()
                            when (category.lowercase()) {
                                "game" -> cat.contains("game") || cat.contains("voucher")
                                "pulsa" -> cat.contains("pulsa") || cat.contains("data") || cat.contains("paket")
                                "tagihan" -> cat.contains("pln") || cat.contains("pdam") || cat.contains("pbb") || cat.contains("samsat") || cat.contains("wifi") || cat.contains("tagihan")
                                "wallet" -> cat.contains("wallet") || cat.contains("dana") || cat.contains("ovo") || cat.contains("gopay") || cat.contains("shopee")
                                else -> cat.contains(category.lowercase())
                            }
                        }
                        
                        trySend(Resource.Success(filteredProducts))
                    } catch (e: Exception) {
                        trySend(Resource.Error("Gagal memproses data: ${e.message}"))
                    }
                }
            }

        awaitClose { subscription.remove() }
    }

    fun getProductsByIds(productIds: Set<String>): Flow<Resource<List<Product>>> = callbackFlow {
        if (productIds.isEmpty()) {
            trySend(Resource.Success(emptyList()))
            awaitClose { }
            return@callbackFlow
        }

        trySend(Resource.Loading)
        
        // Firestore 'in' query maksimal 10-30 item per request
        val subscription = firestore.collection("products")
            .whereIn(FieldPath.documentId(), productIds.toList())
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Unknown Error"))
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val products = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Product::class.java)?.copy(id = doc.id)
                    }
                    trySend(Resource.Success(products))
                }
            }
        awaitClose { subscription.remove() }
    }

    fun getProductById(productId: String): Flow<Resource<Product>> = callbackFlow {
        trySend(Resource.Loading)
        
        val docRef = firestore.collection("products").document(productId)
        val subscription = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Resource.Error(error.message ?: "Unknown Error"))
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                try {
                    val product = snapshot.toObject(Product::class.java)?.copy(id = snapshot.id)
                    if (product != null) {
                        trySend(Resource.Success(product))
                    } else {
                        trySend(Resource.Error("Produk tidak ditemukan"))
                    }
                } catch (e: Exception) {
                    trySend(Resource.Error("Format data salah"))
                }
            } else {
                trySend(Resource.Error("Produk tidak ditemukan"))
            }
        }

        awaitClose { subscription.remove() }
    }
}
