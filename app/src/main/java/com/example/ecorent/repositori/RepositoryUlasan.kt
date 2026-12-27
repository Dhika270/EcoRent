package com.example.ecorent.repositori

import com.example.ecorent.apiservice.ServiceApiEcoRent
import com.example.ecorent.modeldata.Ulasan
import com.example.ecorent.modeldata.UlasanRequest

class RepositoryUlasan(private val api: ServiceApiEcoRent) {
    suspend fun daftar(q: String? = null, rating: Int? = null): List<Ulasan> =
        panggil { api.getUlasan(q, rating) }.wajib()

    suspend fun satu(id: Int): Ulasan = panggil { api.getSatuUlasan(id) }.wajib()

    /** id null = ulasan baru */
    suspend fun simpan(id: Int?, data: UlasanRequest) {
        panggil { if (id == null) api.tambahUlasan(data) else api.ubahUlasan(id, data) }
    }

    suspend fun hapus(id: Int) {
        panggil { api.hapusUlasan(id) }
    }
}
