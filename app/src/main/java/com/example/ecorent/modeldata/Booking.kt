package com.example.ecorent.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class Booking(
    val id: Int,
    val user_id: Int,
    val equipment_id: Int,
    val tgl_sewa: String,
    val tgl_kembali: String,
    val total_biaya: Double,
    val status_booking: String,
    val local_handover_photo_path: String? = null,
    val nama_penyewa: String? = null,
    val nama_alat: String? = null,
    val image_url: String? = null,
    val sudah_diulas: Boolean = false
)

@Serializable
data class BookingRequest(val equipment_id: Int, val tgl_sewa: String, val tgl_kembali: String)

/** Field bernilai null tidak ikut dikirim */
@Serializable
data class UbahBookingRequest(
    val status_booking: String? = null,
    val tgl_sewa: String? = null,
    val tgl_kembali: String? = null,
    val local_handover_photo_path: String? = null
)
