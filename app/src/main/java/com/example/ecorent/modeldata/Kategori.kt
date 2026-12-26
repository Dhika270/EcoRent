package com.example.ecorent.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class Kategori(val id: Int, val nama: String, val deskripsi: String? = null)

@Serializable
data class KategoriRequest(val nama: String, val deskripsi: String)
