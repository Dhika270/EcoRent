package com.example.ecorent.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ecorent.modeldata.Booking
import com.example.ecorent.repositori.RepositoryBooking

class BookingViewModel(private val repo: RepositoryBooking) : DasarViewModel() {
    var status by mutableStateOf<StatusUi<List<Booking>>>(StatusUi.Loading)
        private set
    var kata by mutableStateOf("")
        private set
    var filter by mutableStateOf<String?>(null)
        private set

    fun muat() = muatData({ status = it }) { repo.daftar(kata.ifBlank { null }, filter) }

    fun cari(teks: String) {
        kata = teks
        muat()
    }

    fun pilihStatus(nilai: String?) {
        filter = nilai
        muat()
    }
}
