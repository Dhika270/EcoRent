package com.example.ecorent.viewmodel

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import com.example.ecorent.modeldata.Booking
import com.example.ecorent.modeldata.UbahBookingRequest
import com.example.ecorent.repositori.PenyimpananLokal
import com.example.ecorent.repositori.RepositoryBooking
import com.example.ecorent.uicontroller.route.DestinasiDetailBooking

class DetailBookingViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: RepositoryBooking,
    private val berkas: PenyimpananLokal
) : DasarViewModel() {
    private val id: Int = checkNotNull(savedStateHandle[DestinasiDetailBooking.itemIdArg])
    var status by mutableStateOf<StatusUi<Booking>>(StatusUi.Loading)
        private set

    fun muat() = muatData({ status = it }) { repo.satu(id) }

    fun ubahStatus(baru: String) = jalankan({ muat() }) {
        repo.ubah(id, UbahBookingRequest(status_booking = baru))
    }

    fun ubahTanggal(sewa: String, kembali: String) = jalankan({ muat() }) {
        repo.ubah(id, UbahBookingRequest(tgl_sewa = sewa, tgl_kembali = kembali))
    }

    fun simpanFoto(uri: Uri, lama: String?) = jalankan({ muat() }) {
        val path = berkas.simpan(uri, "serah_terima")
        repo.ubah(id, UbahBookingRequest(local_handover_photo_path = path))
        berkas.hapus(lama)
    }

    fun hapusFoto(path: String) = jalankan({ muat() }) {
        repo.ubah(id, UbahBookingRequest(local_handover_photo_path = ""))
        berkas.hapus(path)
    }

    fun hapus(foto: String?, onSukses: () -> Unit) = jalankan(onSukses) {
        repo.hapus(id)
        berkas.hapus(foto)
    }
}
