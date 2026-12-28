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
fun HalamanKategori(
    isAdmin: Boolean,
    navigateBack: () -> Unit,
    viewModel: KategoriViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.muat() }
    var tampilForm by remember { mutableStateOf(false) }
    var diubah by remember { mutableStateOf<Kategori?>(null) }
    var dihapus by remember { mutableStateOf<Kategori?>(null) }

    KerangkaLayar(
        DestinasiKategori.title, viewModel, navigateUp = navigateBack,
        onTambah = if (isAdmin) ({ diubah = null; tampilForm = true }) else null
    ) { modifier ->
        Column(modifier) {
            KolomCari(viewModel.kata, viewModel::cari, "Cari kategori")
            IsiStatus(viewModel.status, viewModel::muat) { daftar ->
                LazyColumn(Modifier.fillMaxSize()) {
                    items(daftar, key = { it.id }) { kategori ->
                        ListItem(
                            headlineContent = { Text(kategori.nama) },
                            supportingContent = { Text(kategori.deskripsi.orEmpty()) },
                            trailingContent = if (!isAdmin) null else ({
                                Row {
                                    IconButton(onClick = { diubah = kategori; tampilForm = true }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Ubah")
                                    }
                                    IconButton(onClick = { dihapus = kategori }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus")
                                    }
                                }
                            })
                        )
                    }
                }
            }
        }
    }

    if (tampilForm) {
        var nama by remember { mutableStateOf(diubah?.nama.orEmpty()) }
        var deskripsi by remember { mutableStateOf(diubah?.deskripsi.orEmpty()) }
        AlertDialog(
            onDismissRequest = { tampilForm = false },
            title = { Text(if (diubah == null) "Tambah Kategori" else "Ubah Kategori") },
            text = {
                Column {
                    KolomIsian(
                        nama, { nama = it }, "Nama",
                        galat = if (nama.isBlank()) "Wajib diisi" else null
                    )
                    KolomIsian(deskripsi, { deskripsi = it }, "Panduan ramah lingkungan", satuBaris = false)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = nama.isNotBlank() && !viewModel.sedangProses,
                    onClick = { viewModel.simpan(diubah?.id, nama, deskripsi) { tampilForm = false } }
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { tampilForm = false }) { Text("Batal") } }
        )
    }
    dihapus?.let { kategori ->
        DialogKonfirmasi("Hapus kategori ${kategori.nama}?", onYa = {
            viewModel.hapus(kategori.id)
            dihapus = null
        }, onBatal = { dihapus = null })
    }
}
