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
fun HomeScreen(
    isAdmin: Boolean,
    onTambah: () -> Unit,
    onDetail: (Int) -> Unit,
    onKategori: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.muat() }
    KerangkaLayar(
        DestinasiHome.title, viewModel,
        onTambah = if (isAdmin) onTambah else null,
        actions = { TextButton(onClick = onKategori) { Text("Kategori") } }
    ) { modifier ->
        Column(modifier) {
            KolomCari(viewModel.kata, viewModel::cari, "Cari nama alat atau kategori")
            PilihanChip(viewModel.daftarKategori.map { it.nama }, viewModel.kategori, { it }) {
                viewModel.pilihKategori(it)
            }
            PilihanChip(listOf("tersedia", "disewa", "perawatan"), viewModel.ketersediaan, { it }) {
                viewModel.pilihKetersediaan(it)
            }
            IsiStatus(viewModel.status, viewModel::muat) { daftar ->
                if (daftar.isEmpty()) Text("Belum ada alat", Modifier.padding(Dimen.sedang))
                LazyColumn(Modifier.fillMaxSize()) {
                    items(daftar, key = { it.id }) { alat -> ItemAlat(alat) { onDetail(alat.id) } }
                }
            }
        }
    }
}

@Composable
fun ItemAlat(alat: Alat, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth()
            .padding(horizontal = Dimen.sedang, vertical = Dimen.kecil)
            .clickable(onClick = onClick)
    ) {
        alat.image_url?.let { Gambar(SERVER_URL + it, alat.nama_alat) }
        Column(Modifier.padding(Dimen.sedang)) {
            Text(alat.nama_alat, style = MaterialTheme.typography.titleLarge)
            Text(alat.kategori)
            Text("${rupiah(alat.tarif_sewa_per_hari)} / hari", fontWeight = FontWeight.Bold)
            Text("${alat.status_ketersediaan} - kondisi ${alat.kondisi}")
        }
    }
}
