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
fun HalamanDetail(
    isAdmin: Boolean,
    onUbah: (Int) -> Unit,
    onSewa: (Int) -> Unit,
    navigateBack: () -> Unit,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.muat() }
    var konfirmasi by rememberSaveable { mutableStateOf(false) }
    KerangkaLayar(DestinasiDetail.title, viewModel, navigateUp = navigateBack) { modifier ->
        IsiStatus(viewModel.status, viewModel::muat, modifier) { alat ->
            Column(
                modifier.verticalScroll(rememberScrollState()).padding(Dimen.sedang),
                verticalArrangement = Arrangement.spacedBy(Dimen.kecil)
            ) {
                alat.image_url?.let { Gambar(SERVER_URL + it, alat.nama_alat) }
                Text(alat.nama_alat, style = MaterialTheme.typography.headlineSmall)
                Text(alat.deskripsi.orEmpty())
                BarisDetail("Kategori", alat.kategori)
                BarisDetail("Tarif per hari", rupiah(alat.tarif_sewa_per_hari))
                BarisDetail("Status", alat.status_ketersediaan)
                BarisDetail("Kondisi", alat.kondisi)
                if (isAdmin) {
                    Button(onClick = { onUbah(alat.id) }, modifier = Modifier.fillMaxWidth()) { Text("Ubah") }
                    OutlinedButton(onClick = { konfirmasi = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Hapus")
                    }
                } else {
                    Button(
                        onClick = { onSewa(alat.id) },
                        enabled = alat.status_ketersediaan == "tersedia",
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Sewa Alat Ini") }
                }
                HorizontalDivider()
                Text("Ulasan & Kondisi", style = MaterialTheme.typography.titleMedium)
                if (alat.reviews.isEmpty()) Text("Belum ada ulasan")
                alat.reviews.forEach {
                    Text("${it.user?.nama.orEmpty()} - ${it.rating}/5", fontWeight = FontWeight.Bold)
                    Text(it.catatan_kondisi_kembali)
                }
            }
        }
    }
    if (konfirmasi) {
        DialogKonfirmasi("Hapus alat ini?", onYa = {
            konfirmasi = false
            viewModel.hapus(navigateBack)
        }, onBatal = { konfirmasi = false })
    }
}
