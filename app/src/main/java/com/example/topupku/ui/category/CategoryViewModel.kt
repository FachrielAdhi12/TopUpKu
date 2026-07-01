package com.example.topupku.ui.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.topupku.data.model.Product
import com.example.topupku.data.repository.TopUpRepository
import com.example.topupku.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CategoryViewModel : ViewModel() {
    private val repository = TopUpRepository()

    private val _productsResource = MutableStateFlow<Resource<List<Product>>>(Resource.Loading)
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val filteredProducts: StateFlow<Resource<List<Product>>> = combine(
        _productsResource,
        _searchQuery
    ) { resource, query ->
        when (resource) {
            is Resource.Success -> {
                val filtered = if (query.isEmpty()) {
                    resource.data
                } else {
                    resource.data.filter { 
                        it.name.contains(query, ignoreCase = true) 
                    }
                }
                Resource.Success(filtered)
            }
            else -> resource
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Resource.Loading)

    fun fetchProducts(category: String) {
        viewModelScope.launch {
            repository.getProductsByCategory(category).collect { resource ->
                _productsResource.value = resource
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }
}
