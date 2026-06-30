package com.example.topupku.ui.auth

import androidx.lifecycle.ViewModel
import com.example.topupku.utils.Resource
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _authState = MutableStateFlow<Resource<String>?>(null)
    val authState: StateFlow<Resource<String>?> = _authState

    fun login(email: String, password: String) {
        _authState.value = Resource.Loading
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _authState.value = Resource.Success("Login Berhasil!")
                } else {
                    _authState.value = Resource.Error(task.exception?.message ?: "Login Gagal")
                }
            }
    }

    fun register(email: String, password: String) {
        _authState.value = Resource.Loading
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _authState.value = Resource.Success("Registrasi Berhasil!")
                } else {
                    _authState.value = Resource.Error(task.exception?.message ?: "Registrasi Gagal")
                }
            }
    }

    fun resetState() {
        _authState.value = null
    }
}