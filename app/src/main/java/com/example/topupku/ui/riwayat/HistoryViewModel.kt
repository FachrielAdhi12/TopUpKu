package com.example.topupku.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.topupku.data.model.Transaction
import com.example.topupku.data.repository.TopUpRepository
import com.example.topupku.utils.Resource
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel : ViewModel() {
    private val repository = TopUpRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _transactionsResource = MutableStateFlow<Resource<List<Transaction>>>(Resource.Loading)
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedStatus = MutableStateFlow("Semua")
    val selectedStatus: StateFlow<String> = _selectedStatus

    val filteredTransactions: StateFlow<Resource<List<Transaction>>> = combine(
        _transactionsResource,
        _searchQuery,
        _selectedStatus
    ) { resource, query, status ->
        when (resource) {
            is Resource.Success -> {
                var list = resource.data
                
                // Filter Search
                if (query.isNotEmpty()) {
                    list = list.filter { 
                        it.productName.contains(query, ignoreCase = true) || 
                        it.targetId.contains(query, ignoreCase = true) ||
                        it.id.contains(query, ignoreCase = true)
                    }
                }
                
                // Filter Status
                if (status != "Semua") {
                    list = list.filter { it.status == status }
                }
                
                Resource.Success(list)
            }
            else -> resource
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Resource.Loading)

    init {
        fetchTransactions()
    }

    fun fetchTransactions() {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.getUserTransactions(userId).collect {
                _transactionsResource.value = it
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onStatusSelect(status: String) {
        _selectedStatus.value = status
    }
}
