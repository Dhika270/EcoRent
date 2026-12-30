package com.example.ecorent.viewmodel

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.ecorent.modeldata.DetailAlat
import com.example.ecorent.modeldata.Kategori
import com.example.ecorent.modeldata.toDetailAlat
import com.example.ecorent.repositori.GagalApi
import com.example.ecorent.repositori.PenyimpananLokal
import com.example.ecorent.repositori.RepositoryAlat
import com.example.ecorent.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: RepositoryAlat,
    private val berkas: PenyimpananLokal
) : DasarViewModel() {
    private val id: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])
    var detail by mutableStateOf(DetailAlat())
    var daftarKategori by mutableStateOf<List<Kategori>>(emptyList())
        private set
    var foto by mutableStateOf<Uri?>(null)

    init {
        viewModelScope.launch {
            try {
                daftarKategori = repo.daftarKategori()
                detail = repo.satu(id).toDetailAlat()
            } catch (e: GagalApi) {
                pesan = e.message
            }
        }
    }

    fun simpan(onSukses: () -> Unit) = jalankan(onSukses) {
        repo.ubah(id, detail.toRequest())
        foto?.let {
            val (isi, tipe) = berkas.bacaGambar(it)
            repo.unggahFoto(id, isi, tipe)
        }
    }
}
