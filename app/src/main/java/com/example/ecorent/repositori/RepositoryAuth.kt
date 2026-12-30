package com.example.ecorent.repositori

import com.example.ecorent.apiservice.ServiceApiEcoRent
import com.example.ecorent.modeldata.LoginRequest
import com.example.ecorent.modeldata.RefreshRequest
import com.example.ecorent.modeldata.RegisterRequest
import com.example.ecorent.modeldata.Sesi

class RepositoryAuth(
    private val api: ServiceApiEcoRent,
    private val manajerSesi: ManajerSesi
) {
    suspend fun register(data: RegisterRequest) {
        panggil { api.register(data) }
    }

    suspend fun login(email: String, password: String) {
        val data = panggil { api.login(LoginRequest(email, password)) }.wajib()
        manajerSesi.simpan(
            Sesi(data.accessToken, data.refreshToken, data.user.id, data.user.nama, data.user.role)
        )
    }

    suspend fun logout() {
        val token = manajerSesi.sesi.value?.refreshToken
        try {
            if (token != null) panggil { api.logout(RefreshRequest(token)) }
        } catch (e: GagalApi) {
            // sesi lokal tetap dihapus walau server tidak terjangkau
        } finally {
            manajerSesi.hapus()
        }
    }
}
