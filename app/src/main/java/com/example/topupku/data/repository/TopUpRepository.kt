package com.example.topupku.data.repository

import com.example.topupku.data.model.Product
import com.example.topupku.utils.Resource
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class TopUpRepository {
    private val firestore = FirebaseFirestore.getInstance()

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
}
