package com.example.ecorent.repositori

import com.example.ecorent.apiservice.ServiceApiEcoRent
import com.example.ecorent.modeldata.Alat
import com.example.ecorent.modeldata.AlatRequest
import com.example.ecorent.modeldata.Kategori
import com.example.ecorent.modeldata.KategoriRequest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class RepositoryAlat(private val api: ServiceApiEcoRent) {
    suspend fun daftar(q: String? = null, kategori: String? = null, status: String? = null): List<Alat> =
        panggil { api.getAlat(q, kategori, status) }.wajib()

    suspend fun satu(id: Int): Alat = panggil { api.getSatuAlat(id) }.wajib()

    suspend fun tambah(data: AlatRequest): Alat = panggil { api.tambahAlat(data) }.wajib()

    suspend fun ubah(id: Int, data: AlatRequest) {
        panggil { api.ubahAlat(id, data) }
    }

    suspend fun hapus(id: Int) {
        panggil { api.hapusAlat(id) }
    }

    suspend fun unggahFoto(id: Int, isi: ByteArray, tipe: String) {
        val nama = if (tipe == "image/png") "foto.png" else "foto.jpg"
        val part = MultipartBody.Part.createFormData("foto", nama, isi.toRequestBody(tipe.toMediaType()))
        panggil { api.unggahFoto(id, part) }
    }

    suspend fun daftarKategori(q: String? = null): List<Kategori> =
        panggil { api.getKategori(q) }.wajib()

    /** id null = kategori baru */
    suspend fun simpanKategori(id: Int?, data: KategoriRequest) {
        panggil { if (id == null) api.tambahKategori(data) else api.ubahKategori(id, data) }
    }

    suspend fun hapusKategori(id: Int) {
        panggil { api.hapusKategori(id) }
    }
}
