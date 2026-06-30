package com.example.topupku.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.topupku.data.model.Product
import com.example.topupku.data.repository.TopUpRepository
import com.example.topupku.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val repository = TopUpRepository()

    private val _bestSellerProducts = MutableStateFlow<Resource<List<Product>>>(Resource.Loading)
    val bestSellerProducts: StateFlow<Resource<List<Product>>> = _bestSellerProducts

    init {
        getBestSellerProducts()
    }

    fun getBestSellerProducts() {
        viewModelScope.launch {
            repository.getBestSellerProducts().collect { resource ->
                _bestSellerProducts.value = resource
            }
        }
    }
}
