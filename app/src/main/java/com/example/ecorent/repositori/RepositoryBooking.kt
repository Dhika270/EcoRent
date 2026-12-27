package com.example.ecorent.repositori

import com.example.ecorent.apiservice.ServiceApiEcoRent
import com.example.ecorent.modeldata.Booking
import com.example.ecorent.modeldata.BookingRequest
import com.example.ecorent.modeldata.UbahBookingRequest

class RepositoryBooking(private val api: ServiceApiEcoRent) {
    suspend fun daftar(q: String? = null, status: String? = null): List<Booking> =
        panggil { api.getBooking(q, status) }.wajib()

    suspend fun satu(id: Int): Booking = panggil { api.getSatuBooking(id) }.wajib()

    suspend fun tambah(data: BookingRequest): Booking = panggil { api.tambahBooking(data) }.wajib()

    suspend fun ubah(id: Int, data: UbahBookingRequest) {
        panggil { api.ubahBooking(id, data) }
    }

    suspend fun hapus(id: Int) {
        panggil { api.hapusBooking(id) }
    }
}
