package com.example.ecorent.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ecorent.modeldata.User
import com.example.ecorent.repositori.PenyimpananLokal
import com.example.ecorent.repositori.RepositoryPengguna

class AnggotaViewModel(
    private val repo: RepositoryPengguna,
    private val berkas: PenyimpananLokal
) : DasarViewModel() {
    var status by mutableStateOf<StatusUi<List<User>>>(StatusUi.Loading)
        private set
    var kata by mutableStateOf("")
        private set

    fun muat() = muatData({ status = it }) { repo.anggota(kata.ifBlank { null }) }

    fun cari(teks: String) {
        kata = teks
        muat()
    }

    fun adaFoto(path: String?): Boolean = berkas.ada(path)

    fun hapus(user: User) = jalankan({ muat() }) {
        repo.hapusAnggota(user.id)
        berkas.hapus(user.local_id_photo_path)
    }
}
