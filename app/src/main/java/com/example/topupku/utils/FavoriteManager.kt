package com.example.topupku.utils

import android.content.Context
import android.content.SharedPreferences

class FavoriteManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("fav_prefs", Context.MODE_PRIVATE)

    fun toggleFavorite(productId: String) {
        val currentFavs = getFavoriteIds().toMutableSet()
        if (currentFavs.contains(productId)) {
            currentFavs.remove(productId)
        } else {
            currentFavs.add(productId)
        }
        prefs.edit().putStringSet("fav_ids", currentFavs).apply()
    }

    fun isFavorite(productId: String): Boolean {
        return getFavoriteIds().contains(productId)
    }

    fun getFavoriteIds(): Set<String> {
        return prefs.getStringSet("fav_ids", emptySet()) ?: emptySet()
    }
}
