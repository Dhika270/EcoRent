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
fun HalamanUlasan(
    isAdmin: Boolean,
    userId: Int,
    onUbah: (Int, Int) -> Unit,
    viewModel: UlasanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.muat() }
    var dihapus by remember { mutableStateOf<Ulasan?>(null) }

    KerangkaLayar(DestinasiUlasan.title, viewModel) { modifier ->
        Column(modifier) {
            KolomCari(viewModel.kata, viewModel::cari, "Cari catatan kondisi")
            PilihanChip(listOf(1, 2, 3, 4, 5), viewModel.rating, { "$it bintang" }) {
                viewModel.pilihRating(it)
            }
            IsiStatus(viewModel.status, viewModel::muat) { daftar ->
                if (daftar.isEmpty()) Text("Belum ada ulasan", Modifier.padding(Dimen.sedang))
                LazyColumn(Modifier.fillMaxSize()) {
                    items(daftar, key = { it.id }) { u ->
                        ListItem(
                            headlineContent = { Text("${u.nama_alat.orEmpty()} - ${u.rating}/5") },
                            supportingContent = {
                                Column {
                                    Text(u.catatan_kondisi_kembali)
                                    Text("oleh ${u.nama_pengulas.orEmpty()}")
                                }
                            },
                            trailingContent = {
                                Row {
                                    if (u.user_id == userId) {
                                        IconButton(onClick = { onUbah(u.booking_id, u.id) }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Ubah")
                                        }
                                    }
                                    if (isAdmin || u.user_id == userId) {
                                        IconButton(onClick = { dihapus = u }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Hapus")
                                        }
                                    }
                                }
                            }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
    dihapus?.let { u ->
        DialogKonfirmasi("Hapus ulasan ini?", onYa = {
            viewModel.hapus(u.id)
            dihapus = null
        }, onBatal = { dihapus = null })
    }
}
