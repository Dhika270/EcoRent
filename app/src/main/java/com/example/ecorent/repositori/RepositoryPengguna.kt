package com.example.ecorent.repositori

import com.example.ecorent.apiservice.ServiceApiEcoRent
import com.example.ecorent.modeldata.ProfilRequest
import com.example.ecorent.modeldata.User

class RepositoryPengguna(private val api: ServiceApiEcoRent) {
    suspend fun profil(): User = panggil { api.getProfil() }.wajib()

    suspend fun ubahProfil(data: ProfilRequest) {
        panggil { api.ubahProfil(data) }
    }

    suspend fun anggota(q: String? = null): List<User> = panggil { api.getAnggota(q) }.wajib()

    suspend fun hapusAnggota(id: Int) {
        panggil { api.hapusAnggota(id) }
    }
}
