@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ecorent.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.ecorent.modeldata.*
import com.example.ecorent.repositori.SERVER_URL
import com.example.ecorent.uicontroller.route.*
import com.example.ecorent.ui.theme.Dimen
import com.example.ecorent.viewmodel.*
import com.example.ecorent.viewmodel.provider.PenyediaViewModel
import java.io.File
import java.time.Instant
import java.time.ZoneOffset

@Composable
fun HalamanEntry(
    navigateBack: () -> Unit,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    KerangkaLayar(DestinasiEntry.title, viewModel, navigateUp = navigateBack) { modifier ->
        FormAlat(
            detail = viewModel.detail,
            daftarKategori = viewModel.daftarKategori,
            foto = viewModel.foto,
            onUbah = { viewModel.detail = it },
            onFoto = { viewModel.foto = it },
            bisaSimpan = viewModel.detail.valid && !viewModel.sedangProses,
            onSimpan = { viewModel.simpan(navigateBack) },
            modifier = modifier
        )
    }
}

/** Dipakai bersama oleh layar tambah dan ubah alat */
@Composable
fun FormAlat(
    detail: DetailAlat,
    daftarKategori: List<Kategori>,
    foto: Uri?,
    onUbah: (DetailAlat) -> Unit,
    onFoto: (Uri) -> Unit,
    bisaSimpan: Boolean,
    onSimpan: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(Dimen.sedang),
        verticalArrangement = Arrangement.spacedBy(Dimen.kecil)
    ) {
        KolomIsian(detail.nama, { onUbah(detail.copy(nama = it)) }, "Nama alat*")
        Text("Kategori*")
        PilihanChip(daftarKategori.map { it.nama }, detail.kategori, { it }, semua = false) {
            onUbah(detail.copy(kategori = it.orEmpty()))
        }
        KolomIsian(
            detail.tarif, { onUbah(detail.copy(tarif = it)) }, "Tarif sewa per hari*", angka = true,
            galat = if (detail.tarif.isNotEmpty() && !detail.tarifValid) "Harus angka lebih dari 0" else null
        )
        KolomIsian(detail.kondisi, { onUbah(detail.copy(kondisi = it)) }, "Kondisi*")
        KolomIsian(detail.deskripsi, { onUbah(detail.copy(deskripsi = it)) }, "Deskripsi", satuBaris = false)
        Text("Status ketersediaan")
        PilihanChip(listOf("tersedia", "disewa", "perawatan"), detail.status, { it }, semua = false) {
            onUbah(detail.copy(status = it ?: "tersedia"))
        }
        foto?.let { Gambar(it, "Foto dipilih") }
        TombolPilihFoto("Pilih Foto Alat (JPG/PNG, maks 2 MB)", onFoto)
        Button(onClick = onSimpan, enabled = bisaSimpan, modifier = Modifier.fillMaxWidth()) {
            Text("Simpan")
        }
    }
}
