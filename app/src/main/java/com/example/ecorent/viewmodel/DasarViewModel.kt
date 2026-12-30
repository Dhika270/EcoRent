package com.example.ecorent.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecorent.repositori.GagalApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUi<out T> {
    data class Success<T>(val data: T) : StatusUi<T>
    data class Error(val pesan: String) : StatusUi<Nothing>
    object Loading : StatusUi<Nothing>
}

abstract class DasarViewModel : ViewModel() {
    var pesan by mutableStateOf<String?>(null)
    var sedangProses by mutableStateOf(false)
        private set
    private var jobMuat: Job? = null

    /** Memuat data layar; pemuatan lama dibatalkan agar hasil pencarian tidak tertukar */
    protected fun <T> muatData(tampung: (StatusUi<T>) -> Unit, blok: suspend () -> T) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            tampung(StatusUi.Loading)
            try {
                tampung(StatusUi.Success(blok()))
            } catch (e: GagalApi) {
                tampung(StatusUi.Error(e.message.orEmpty()))
            }
        }
    }

    /** Menjalankan simpan/hapus; tombol dinonaktifkan selama proses */
    protected fun jalankan(onSukses: () -> Unit = {}, blok: suspend () -> Unit) {
        if (sedangProses) return
        sedangProses = true
        viewModelScope.launch {
            try {
                blok()
                onSukses()
            } catch (e: GagalApi) {
                pesan = e.message
            } catch (e: IOException) {
                pesan = e.message
            } finally {
                sedangProses = false
            }
        }
    }
}
