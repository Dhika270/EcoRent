package com.example.ecorent.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class Alat(
    val id: Int,
    val nama_alat: String,
    val kategori: String,
    val deskripsi: String? = null,
    val tarif_sewa_per_hari: Double,
    val status_ketersediaan: String = "tersedia",
    val kondisi: String = "",
    val image_url: String? = null,
    val reviews: List<Ulasan> = emptyList()
)

@Serializable
data class AlatRequest(
    val nama_alat: String,
    val kategori: String,
    val deskripsi: String,
    val tarif_sewa_per_hari: Double,
    val status_ketersediaan: String,
    val kondisi: String
)

/** Isi form tambah/ubah alat */
data class DetailAlat(
    val nama: String = "",
    val kategori: String = "",
    val deskripsi: String = "",
    val tarif: String = "",
    val status: String = "tersedia",
    val kondisi: String = ""
) {
    val tarifValid: Boolean get() = (tarif.toDoubleOrNull() ?: 0.0) > 0
    val valid: Boolean
        get() = nama.isNotBlank() && kategori.isNotBlank() && kondisi.isNotBlank() && tarifValid

    fun toRequest() = AlatRequest(
        nama_alat = nama.trim(),
        kategori = kategori,
        deskripsi = deskripsi.trim(),
        tarif_sewa_per_hari = tarif.toDouble(),
        status_ketersediaan = status,
        kondisi = kondisi.trim()
    )
}

fun Alat.toDetailAlat() = DetailAlat(
    nama = nama_alat,
    kategori = kategori,
    deskripsi = deskripsi.orEmpty(),
    tarif = tarif_sewa_per_hari.toLong().toString(),
    status = status_ketersediaan,
    kondisi = kondisi
)
