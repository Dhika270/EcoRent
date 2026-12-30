package com.example.ecorent.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import com.example.ecorent.modeldata.Alat
import com.example.ecorent.modeldata.BookingRequest
import com.example.ecorent.repositori.RepositoryAlat
import com.example.ecorent.repositori.RepositoryBooking
import com.example.ecorent.uicontroller.route.DestinasiEntryBooking
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class EntryBookingViewModel(
    savedStateHandle: SavedStateHandle,
    private val repoAlat: RepositoryAlat,
    private val repoBooking: RepositoryBooking
) : DasarViewModel() {
    private val idAlat: Int = checkNotNull(savedStateHandle[DestinasiEntryBooking.itemIdArg])
    var status by mutableStateOf<StatusUi<Alat>>(StatusUi.Loading)
        private set
    var tglSewa by mutableStateOf("")
    var tglKembali by mutableStateOf("")

    // format YYYY-MM-DD bisa dibandingkan langsung sebagai teks
    val tanggalValid: Boolean
        get() = tglSewa.isNotBlank() && tglKembali.isNotBlank() && tglKembali >= tglSewa

    val jumlahHari: Long
        get() = if (!tanggalValid) 0 else
            maxOf(1, ChronoUnit.DAYS.between(LocalDate.parse(tglSewa), LocalDate.parse(tglKembali)))

    fun muat() = muatData({ status = it }) { repoAlat.satu(idAlat) }

    fun ajukan(onSukses: () -> Unit) = jalankan(onSukses) {
        repoBooking.tambah(BookingRequest(idAlat, tglSewa, tglKembali))
    }
}
