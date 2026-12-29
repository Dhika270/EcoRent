package com.example.ecorent.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Int,
    val nama: String,
    val email: String = "",
    val role: String = "member",
    val no_identitas: String = "",
    val local_id_photo_path: String? = null
)

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    val no_identitas: String,
    val role: String
)

@Serializable
data class DataLogin(val accessToken: String, val refreshToken: String, val user: User)

@Serializable
data class RefreshRequest(val refreshToken: String)

@Serializable
data class DataToken(val accessToken: String)

@Serializable
data class ProfilRequest(
    val nama: String,
    val no_identitas: String,
    val local_id_photo_path: String? = null,
    val password_lama: String? = null,
    val password_baru: String? = null
)

/** Data sesi yang disimpan di perangkat */
data class Sesi(
    val accessToken: String,
    val refreshToken: String,
    val userId: Int,
    val nama: String,
    val role: String
) {
    val isAdmin: Boolean get() = role == "admin"
}
