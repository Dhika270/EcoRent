package com.example.ecorent.repositori

import android.content.Context
import com.example.ecorent.modeldata.Sesi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Menyimpan token dan role pengguna di penyimpanan privat aplikasi */
class ManajerSesi(context: Context) {
    private val prefs = context.getSharedPreferences("sesi_ecorent", Context.MODE_PRIVATE)
    private val _sesi = MutableStateFlow(baca())
    val sesi: StateFlow<Sesi?> = _sesi.asStateFlow()

    private fun baca(): Sesi? {
        val access = prefs.getString("access", null) ?: return null
        val refresh = prefs.getString("refresh", null) ?: return null
        return Sesi(
            accessToken = access,
            refreshToken = refresh,
            userId = prefs.getInt("id", 0),
            nama = prefs.getString("nama", "").orEmpty(),
            role = prefs.getString("role", "member").orEmpty()
        )
    }

    fun simpan(sesi: Sesi) {
        prefs.edit()
            .putString("access", sesi.accessToken)
            .putString("refresh", sesi.refreshToken)
            .putInt("id", sesi.userId)
            .putString("nama", sesi.nama)
            .putString("role", sesi.role)
            .apply()
        _sesi.value = sesi
    }

    fun hapus() {
        prefs.edit().clear().apply()
        _sesi.value = null
    }
}
