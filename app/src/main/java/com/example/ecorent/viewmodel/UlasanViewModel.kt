package com.example.ecorent.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ecorent.modeldata.Ulasan
import com.example.ecorent.repositori.RepositoryUlasan

class UlasanViewModel(private val repo: RepositoryUlasan) : DasarViewModel() {
    var status by mutableStateOf<StatusUi<List<Ulasan>>>(StatusUi.Loading)
        private set
    var kata by mutableStateOf("")
        private set
    var rating by mutableStateOf<Int?>(null)
        private set

    fun muat() = muatData({ status = it }) { repo.daftar(kata.ifBlank { null }, rating) }

    fun cari(teks: String) {
        kata = teks
        muat()
    }

    fun pilihRating(nilai: Int?) {
        rating = nilai
        muat()
    }

    fun hapus(id: Int) = jalankan({ muat() }) { repo.hapus(id) }
}
