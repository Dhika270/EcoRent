package com.example.ecorent.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.ecorent.modeldata.UlasanRequest
import com.example.ecorent.repositori.GagalApi
import com.example.ecorent.repositori.RepositoryUlasan
import com.example.ecorent.uicontroller.route.DestinasiFormUlasan
import kotlinx.coroutines.launch

class FormUlasanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: RepositoryUlasan
) : DasarViewModel() {
    private var bookingId: Int = checkNotNull(savedStateHandle[DestinasiFormUlasan.bookingIdArg])
    private val ulasanId: Int? =
        savedStateHandle.get<Int>(DestinasiFormUlasan.ulasanIdArg)?.takeIf { it > 0 }

    var rating by mutableStateOf(5)
    var catatan by mutableStateOf("")
    val modeUbah: Boolean get() = ulasanId != null

    init {
        ulasanId?.let { id ->
            viewModelScope.launch {
                try {
                    val u = repo.satu(id)
                    bookingId = u.booking_id
                    rating = u.rating
                    catatan = u.catatan_kondisi_kembali
                } catch (e: GagalApi) {
                    pesan = e.message
                }
            }
        }
    }

    fun simpan(onSukses: () -> Unit) = jalankan(onSukses) {
        repo.simpan(ulasanId, UlasanRequest(bookingId, rating, catatan.trim()))
    }
}
