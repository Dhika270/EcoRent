package com.example.ecorent.viewmodel

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ecorent.modeldata.ProfilRequest
import com.example.ecorent.modeldata.User
import com.example.ecorent.repositori.PenyimpananLokal
import com.example.ecorent.repositori.RepositoryAuth
import com.example.ecorent.repositori.RepositoryPengguna

class ProfilViewModel(
    private val repo: RepositoryPengguna,
    private val repoAuth: RepositoryAuth,
    private val berkas: PenyimpananLokal
) : DasarViewModel() {
    var status by mutableStateOf<StatusUi<User>>(StatusUi.Loading)
        private set
    var nama by mutableStateOf("")
    var noIdentitas by mutableStateOf("")
    var passwordLama by mutableStateOf("")
    var passwordBaru by mutableStateOf("")
    var pathFoto by mutableStateOf<String?>(null)
        private set

    val valid: Boolean
        get() = nama.isNotBlank() && noIdentitas.isNotBlank() &&
            (passwordBaru.isEmpty() || (passwordBaru.length >= 6 && passwordLama.isNotEmpty()))

    fun muat() = muatData({ status = it }) {
        repo.profil().also {
            nama = it.nama
            noIdentitas = it.no_identitas
            pathFoto = it.local_id_photo_path
        }
    }

    fun adaFoto(): Boolean = berkas.ada(pathFoto)

    private suspend fun kirim(path: String?) {
        repo.ubahProfil(
            ProfilRequest(
                nama = nama.trim(),
                no_identitas = noIdentitas.trim(),
                local_id_photo_path = path,
                password_lama = passwordLama.ifEmpty { null },
                password_baru = passwordBaru.ifEmpty { null }
            )
        )
    }

    fun simpan() = jalankan({
        passwordLama = ""
        passwordBaru = ""
        pesan = "Profil tersimpan"
    }) { kirim(null) }

    fun simpanFoto(uri: Uri) = jalankan({ pesan = "Foto identitas tersimpan" }) {
        val lama = pathFoto
        val baru = berkas.simpan(uri, "identitas")
        repo.ubahProfil(ProfilRequest(nama.trim(), noIdentitas.trim(), baru))
        berkas.hapus(lama)
        pathFoto = baru
    }

    fun hapusFoto() = jalankan({ pesan = "Foto identitas dihapus" }) {
        // teks kosong = server mengosongkan kolom path
        repo.ubahProfil(ProfilRequest(nama.trim(), noIdentitas.trim(), ""))
        berkas.hapus(pathFoto)
        pathFoto = null
    }

    fun logout() = jalankan { repoAuth.logout() }
}
