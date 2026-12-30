package com.example.ecorent.viewmodel

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.ecorent.modeldata.DetailAlat
import com.example.ecorent.modeldata.Kategori
import com.example.ecorent.repositori.GagalApi
import com.example.ecorent.repositori.PenyimpananLokal
import com.example.ecorent.repositori.RepositoryAlat
import kotlinx.coroutines.launch

class EntryViewModel(
    private val repo: RepositoryAlat,
    private val berkas: PenyimpananLokal
) : DasarViewModel() {
    var detail by mutableStateOf(DetailAlat())
    var daftarKategori by mutableStateOf<List<Kategori>>(emptyList())
        private set
    var foto by mutableStateOf<Uri?>(null)
    private var idBaru: Int? = null

    init {
        viewModelScope.launch {
            try {
                daftarKategori = repo.daftarKategori()
            } catch (e: GagalApi) {
                pesan = e.message
            }
        }
    }

    fun simpan(onSukses: () -> Unit) = jalankan(onSukses) {
        // jika unggah foto gagal, menekan Simpan lagi tidak membuat alat ganda
        val id = idBaru?.also { repo.ubah(it, detail.toRequest()) }
            ?: repo.tambah(detail.toRequest()).id.also { idBaru = it }
        foto?.let {
            val (isi, tipe) = berkas.bacaGambar(it)
            repo.unggahFoto(id, isi, tipe)
        }
    }
}
