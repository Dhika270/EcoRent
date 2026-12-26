package com.example.ecorent.modeldata

import kotlinx.serialization.Serializable

/** Format respons backend: { success, message, data } */
@Serializable
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T? = null
)
