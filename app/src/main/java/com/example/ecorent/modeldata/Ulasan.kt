package com.example.ecorent.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class Ulasan(
    val id: Int,
    val booking_id: Int,
    val user_id: Int,
    val rating: Int,
    val catatan_kondisi_kembali: String,
    val nama_pengulas: String? = null,
    val nama_alat: String? = null,
    val user: PengulasRingkas? = null
)

@Serializable
data class PengulasRingkas(val id: Int, val nama: String)

@Serializable
data class UlasanRequest(val booking_id: Int, val rating: Int, val catatan_kondisi_kembali: String)
