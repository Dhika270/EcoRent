package com.example.ecorent.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ecorent.modeldata.Kategori
import com.example.ecorent.modeldata.KategoriRequest
import com.example.ecorent.repositori.RepositoryAlat

class KategoriViewModel(private val repo: RepositoryAlat) : DasarViewModel() {
    var status by mutableStateOf<StatusUi<List<Kategori>>>(StatusUi.Loading)
        private set
    var kata by mutableStateOf("")
        private set

    fun muat() = muatData({ status = it }) { repo.daftarKategori(kata.ifBlank { null }) }

    fun cari(teks: String) {
        kata = teks
        muat()
    }

    fun simpan(id: Int?, nama: String, deskripsi: String, onSukses: () -> Unit) =
        jalankan({ onSukses(); muat() }) {
            repo.simpanKategori(id, KategoriRequest(nama.trim(), deskripsi.trim()))
        }

    fun hapus(id: Int) = jalankan({ muat() }) { repo.hapusKategori(id) }
}
