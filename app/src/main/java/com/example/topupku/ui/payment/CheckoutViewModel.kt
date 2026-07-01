package com.example.topupku.ui.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.topupku.data.model.Transaction
import com.example.topupku.data.repository.TopUpRepository
import com.example.topupku.utils.Resource
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CheckoutViewModel : ViewModel() {
    private val repository = TopUpRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _saveStatus = MutableStateFlow<Resource<Unit>?>(null)
    val saveStatus: StateFlow<Resource<Unit>?> = _saveStatus

    fun saveTransaction(
        productName: String,
        targetId: String,
        nominalName: String,
        price: String,
        methodId: String
    ) {
        val currentUserId = auth.currentUser?.uid ?: return
        
        viewModelScope.launch {
            _saveStatus.value = Resource.Loading
            val transaction = Transaction(
                userId = currentUserId,
                productName = productName,
                targetId = targetId,
                nominalName = nominalName,
                price = price,
                paymentMethod = methodId
            )
            _saveStatus.value = repository.saveTransaction(transaction)
        }
    }
    
    fun resetStatus() {
        _saveStatus.value = null
    }
}
