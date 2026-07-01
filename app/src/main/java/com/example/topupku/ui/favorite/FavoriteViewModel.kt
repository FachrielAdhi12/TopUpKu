package com.example.topupku.ui.favorite

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.topupku.data.model.Product
import com.example.topupku.data.repository.TopUpRepository
import com.example.topupku.utils.FavoriteManager
import com.example.topupku.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoriteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TopUpRepository()
    private val favoriteManager = FavoriteManager(application)

    private val _favResource = MutableStateFlow<Resource<List<Product>>>(Resource.Loading)
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory: StateFlow<String> = _selectedCategory

    val filteredFavorites: StateFlow<Resource<List<Product>>> = combine(
        _favResource,
        _searchQuery,
        _selectedCategory
    ) { resource, query, category ->
        when (resource) {
            is Resource.Success -> {
                var list = resource.data
                
                // Filter Search
                if (query.isNotEmpty()) {
                    list = list.filter { it.name.contains(query, ignoreCase = true) }
                }
                
                // Filter Category
                if (category != "Semua") {
                    list = list.filter { product ->
                        val cat = product.category.lowercase()
                        when (category) {
                            "Game" -> cat.contains("game") || cat.contains("voucher")
                            "Pulsa" -> cat.contains("pulsa") || cat.contains("data")
                            "Tagihan" -> cat.contains("tagihan") || cat.contains("pln") || cat.contains("pdam")
                            "E-Wallet" -> cat.contains("wallet") || cat.contains("dana") || cat.contains("ovo")
                            else -> true
                        }
                    }
                }
                
                Resource.Success(list)
            }
            else -> resource
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Resource.Loading)

    init {
        refreshFavorites()
    }

    fun refreshFavorites() {
        val favIds = favoriteManager.getFavoriteIds()
        viewModelScope.launch {
            repository.getProductsByIds(favIds).collect {
                _favResource.value = it
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelect(category: String) {
        _selectedCategory.value = category
    }
}
