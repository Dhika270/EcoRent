package com.example.ecorent.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ecorent.repositori.RepositoryAuth

class LoginViewModel(private val repo: RepositoryAuth) : DasarViewModel() {
    var email by mutableStateOf("")
    var password by mutableStateOf("")

    val valid: Boolean get() = email.isNotBlank() && password.isNotBlank()

    fun login() = jalankan { repo.login(email.trim(), password) }
}
