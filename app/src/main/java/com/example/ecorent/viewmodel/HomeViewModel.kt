package com.example.ecorent.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.ecorent.modeldata.Alat
import com.example.ecorent.modeldata.Kategori
import com.example.ecorent.repositori.GagalApi
import com.example.ecorent.repositori.RepositoryAlat
import kotlinx.coroutines.launch

class HomeViewModel(private val repo: RepositoryAlat) : DasarViewModel() {
    var status by mutableStateOf<StatusUi<List<Alat>>>(StatusUi.Loading)
        private set
    var daftarKategori by mutableStateOf<List<Kategori>>(emptyList())
        private set
    var kata by mutableStateOf("")
        private set
    var kategori by mutableStateOf<String?>(null)
        private set
    var ketersediaan by mutableStateOf<String?>(null)
        private set

    fun muat() {
        muatData({ status = it }) { repo.daftar(kata.ifBlank { null }, kategori, ketersediaan) }
        viewModelScope.launch {
            try {
                daftarKategori = repo.daftarKategori()
            } catch (e: GagalApi) {
                pesan = e.message
            }
        }
    }

    fun cari(teks: String) {
        kata = teks
        muatData({ status = it }) { repo.daftar(kata.ifBlank { null }, kategori, ketersediaan) }
    }

    fun pilihKategori(nama: String?) {
        kategori = nama
        muat()
    }

    fun pilihKetersediaan(nilai: String?) {
        ketersediaan = nilai
        muat()
    }
}
