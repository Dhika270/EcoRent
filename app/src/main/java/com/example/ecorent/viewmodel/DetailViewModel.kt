package com.example.ecorent.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import com.example.ecorent.modeldata.Alat
import com.example.ecorent.repositori.RepositoryAlat
import com.example.ecorent.uicontroller.route.DestinasiDetail

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: RepositoryAlat
) : DasarViewModel() {
    private val id: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])
    var status by mutableStateOf<StatusUi<Alat>>(StatusUi.Loading)
        private set

    fun muat() = muatData({ status = it }) { repo.satu(id) }

    fun hapus(onSukses: () -> Unit) = jalankan(onSukses) { repo.hapus(id) }
}
