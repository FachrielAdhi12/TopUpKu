package com.example.topupku.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.topupku.data.model.Product
import com.example.topupku.data.repository.TopUpRepository
import com.example.topupku.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DetailViewModel : ViewModel() {
    private val repository = TopUpRepository()

    private val _product = MutableStateFlow<Resource<Product>>(Resource.Loading)
    val product: StateFlow<Resource<Product>> = _product

    fun getProductDetail(productId: String) {
        viewModelScope.launch {
            repository.getProductById(productId).collect { resource ->
                _product.value = resource
            }
        }
    }
}
