package com.example.ecorent.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ecorent.modeldata.RegisterRequest
import com.example.ecorent.repositori.RepositoryAuth

class RegisterViewModel(private val repo: RepositoryAuth) : DasarViewModel() {
    var nama by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var noIdentitas by mutableStateOf("")
    var role by mutableStateOf("member")

    val emailValid: Boolean get() = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$").matches(email.trim())
    val passwordValid: Boolean get() = password.length >= 6
    val valid: Boolean
        get() = nama.isNotBlank() && noIdentitas.isNotBlank() && emailValid && passwordValid

    fun daftar(onSukses: () -> Unit) = jalankan(onSukses) {
        repo.register(RegisterRequest(nama.trim(), email.trim(), password, noIdentitas.trim(), role))
    }
}
